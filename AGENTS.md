# AGENTS.md

## Build & Test Commands

```bash
# Build the project
./mvnw clean package

# Run in development mode
./mvnw quarkus:dev

# Run tests
./mvnw test

# Build Docker image
docker build -t mail-hawk-java .
```

## Code Style

- Use Java 21 features (records, pattern matching)
- Use Lombok `@Builder` for model classes
- Follow standard Java naming conventions
- Keep methods focused and under 50 lines
- Use meaningful variable names
- Prefer immutable objects where possible
- Use `@RequiredArgsConstructor(onConstructor_ = @Inject)` for dependency injection
- **Avoid wildcard imports** - use specific imports instead (e.g., `import java.util.List` not `import java.util.*`)
- Order methods by visibility: public first, then protected/package-private, then private
- **Use `final` on all variables, parameters, and exception catch blocks** where applicable
- **Maximum line length is 120 characters**
- Break long lines logically (after commas, before operators, after method parameters)
- **Always use braces `{}` for if/for/while statements** - one-line if statements are not allowed

## Architecture

```
src/main/java/com/amfalmeida/mailhawk/
├── api/               # REST endpoints
│   ├── ApiKeyFilter.java        # Checks X-API-Key on @ApiKeyRequired resources (403 unless api-enabled + api-key)
│   ├── ApiKeyRequired.java      # Name binding for ApiKeyFilter
│   ├── InvoiceRequest.java      # JSON body: date, entityName, description, raw QR string
│   ├── FileInvoiceRequest.java  # JSON body: date, entityName, description, base64 PDF or image
│   └── InvoiceResource.java     # POST /api/invoices (raw QR) and /file (base64 PDF or image): parse and store (needs app.api-enabled + app.api-key)
├── client/            # REST clients
│   ├── ActualBudgetClient.java  # Actual Budget HTTP API client
│   ├── JsonLoggingFilter.java   # JSON logging/serialization filter
│   └── dto/                     # TransactionDto, TransactionImportRequest
├── config/            # Configuration interfaces (SmallRye Config)
│   ├── ActualConfig.java        # Actual Budget configuration
│   ├── AppConfig.java          # Application configuration
│   ├── MailConfig.java         # Mail configuration (pdfPasswords as List<String>)
│   └── SheetsConfig.java       # Google Sheets configuration
├── email/             # Email access and processing
│   ├── EmailClient.java         # IMAP connection, search, subject filtering, invoice extraction
│   ├── EmailProcessor.java      # Email processing pipeline (search → dedupe → extract → callbacks)
│   └── model/                   # Data models (use @Builder)
│       ├── Invoice.java         # Invoice with InvoiceContent
│       ├── InvoiceContent.java  # Invoice data (renamed from QrCodeContent)
│       ├── InvoiceType.java     # Invoice type configuration
│       ├── InvoiceResult.java   # Outcome of InvoiceProcessor.storeInvoice (API response)
│       ├── RecurrentBill.java   # Recurrent bill model
│       └── SheetsResult.java
├── service/           # Business services
│   ├── EmailService.java        # Scheduled email check job (scheduling only)
│   ├── ApplicationInfo.java     # Startup logging of version from git.properties
│   ├── SearchTermBuilder.java   # IMAP search term construction
│   ├── InvoiceProcessor.java    # Invoice processing pipeline
│   ├── ApiInvoiceService.java   # API use cases: store a raw QR string or every invoice in an uploaded file (throws InvoiceRequestException)
│   ├── RecurrentBillService.java # Recurrent bill processing (scheduled)
│   ├── SheetsService.java      # Google Sheets integration + invoice-type config caches
│   ├── ProcessedInvoiceCache.java # Caffeine cache of processed invoices (24h TTL)
│   ├── ActualBudgetService.java # Actual Budget transaction import
│   └── QrCodeParser.java       # QR code and PDF parsing
└── health/            # Health checks (SchedulerHealthCheck = liveness, MailConnectionHealthCheck = readiness)
```

## Key Dependencies

- Java 21
- Quarkus 3.34.x
- Caffeine (in-memory caches)
- Jakarta Mail (IMAP)
- Google ZXing (QR codes)
- Apache PDFBox (PDF processing, supports encrypted PDFs with passwords)
- Google Sheets API
- Actual Budget HTTP API
- Lombok

### System Dependencies (Optional)

For PDFs with QR codes that ZXing cannot detect, install zbar and poppler:

- **Docker**: Already included in Dockerfile
- **macOS**: `brew install zbar poppler`
- **Ubuntu/Debian**: `apt-get install libzbar0 poppler-utils`

## Configuration

### Subject Filter

Email subject filtering uses **comma-separated terms** (not regex):

```properties
# application.properties
mail.subject-terms=fatura,factura,extracto,recibo

# .env
MAIL_SUBJECT_TERMS=fatura,factura,extracto,recibo
```

**How it works:**
1. Server-side: Date filter (ReceivedDateTerm)
2. Client-side: Case-insensitive contains check for each term

### Minimum Attachment Size

Server-side filtering to skip small messages (likely without attachments):

```properties
# application.properties
mail.min-attachment-size=10240

# .env
MAIL_MIN_ATTACHMENT_SIZE=10240
```

**How it works:**
1. Server-side: SizeTerm filter combined with date filter (messages >= size)
2. Set to 0 to disable (default)
3. Client-side `hasAttachments()` check still runs as safety net
4. Useful for IMAP servers that support SIZE search criterion

### PDF Passwords

PDF passwords are configured as comma-separated values (parsed automatically by Quarkus):

```properties
# application.properties
mail.pdf-passwords=password1,password2,password3

# .env
MAIL_PDF_PASSWORDS=password1,password2,password3
```

**How it works:**
1. Try opening PDF without password
2. If `InvalidPasswordException` is thrown, try each configured password
3. Log outcome without exposing passwords

### Recurrent Bills

Recurrent bills are read from a Google Sheets tab (configurable):

```properties
# application.properties
sheets.recurrent-sheet=recurrent
app.recurrent-check-interval=360

# .env
SHEETS_RECURRENT_SHEET=recurrent
APP_RECURRENT_CHECK_INTERVAL=360
```

**Sheet columns:** A Type, B (unused), C Entity Email, D Entity Name, E NIF, F Customer NIF, G Value, H Tax (ignored), I Payment day, J Until (optional), K Local (optional; the invoices sheet local), L Comments

**Processing:**
1. Scheduled job runs at configurable interval (default: 360 seconds)
2. Checks if payment day matches current day
3. Validates "Until" date (optional, empty = forever)
4. Creates invoice with ID: `REC-{entityName}-{YYYY-MM}`
5. Appends to Sheets; only if that didn't fail, imports into Actual Budget and marks it in `ProcessedInvoiceCache`
   (key `RECURRENT:{invoiceId}`), so a failed Sheets write is retried on the next run

### In-memory caches (no database)

There is no database. Deduplication and lookups use Caffeine caches, and Google Sheets is the source of truth:

| Cache | Where | Expiry (config) |
|-------|-------|-----------------|
| Processed invoices (SHA-256 of raw QR) | `ProcessedInvoiceCache` | `app.processed-invoice-cache-hours` (24) |
| Processed message IDs | `EmailProcessor` | `mail.message-cache-expire-seconds` (1800) |
| Last email check time | `EmailService` | `app.last-checked-cache-hours` (24) |
| Invoice-type configs by NIF / email | `SheetsService` | `app.config-cache-hours` (1) |

Caches are empty after a restart. The Sheets duplicate check (raw QR in column AE) then prevents duplicate rows,
and the Actual Budget `imported_id` prevents duplicate transactions.

### Actual Budget Integration

Requires [ha-actual-http-api](https://github.com/amfalmeida/ha-actual-http-api) running alongside Actual Budget.

```properties
# Enable integration
ACTUAL_ENABLED=true
ACTUAL_URL=http://your-server:5007
ACTUAL_API_KEY=your-api-key
ACTUAL_BUDGET_SYNC_ID=your-budget-sync-id
ACTUAL_ACCOUNT_ID=your-account-id
```

**Transaction fields:**
- `account` - from config
- `date` - invoice date from InvoiceContent
- `amount` - total * 100 (negative)
- `payee_name` - invoice type/entity
- `notes` - invoice filename
- `imported_id` - ATCUD for deduplication
- `cleared` - true

### Google Sheets

Sheet names are configurable and support spaces:

```properties
sheets.sheet-name=Bills values
sheets.config-sheet=config
sheets.recurrent-sheet=recurrent
```

## Model Classes

All model classes use Lombok `@Builder` and `@Data`:

```java
Invoice invoice = Invoice.builder()
    .id(invoiceId)
    .subject("Recurrent: " + entityName)
    .date(LocalDate.now())
    .invoiceContent(invoiceContent)
    .invoiceType(invoiceType)
    .build();

InvoiceContent content = InvoiceContent.builder()
    .invoiceId(id)
    .issuerTin(tin)
    .total(amount)
    .build();
```

## Docker

Full stack with docker-compose.yml includes:
- mail-hawk (port 8080: health, port 8081: invoice API)
- actual-http-api (port 5007)
- actual-budget (port 5006)

```bash
docker-compose up -d
```

## Important Notes

1. **Lombok + Quarkus**: Use `@RequiredArgsConstructor(onConstructor_ = @Inject)` for constructor injection
2. **ConfigMapping defaults**: All fields need `@WithDefault("")` or app fails without env vars
3. **Health checks**: Liveness (`SchedulerHealthCheck`, used by the HA watchdog) must only check the scheduler;
   IMAP connectivity belongs in readiness (`MailConnectionHealthCheck`) so mail outages don't restart the add-on
4. **IMAP search**: Date filter works reliably; size filter (`SizeTerm`) is available but may not work on all servers; filter subjects in Java
5. **REST Client JSON**: Uses `JsonLoggingFilter` with Jackson ObjectMapper for proper serialization
6. **InvoiceContent**: Previously named `QrCodeContent`, renamed to better reflect its purpose
7. **Model naming**: Use `invoiceContent` variable name (not `qrCode` or `qr`)
8. **Build info (git.properties)**: `git-commit-id-maven-plugin` generates a slim `git.properties` at build time
   (filtered with `includeOnlyProperties` so no PII like build-user email or commit messages ship in the jar).
   `ApplicationInfo` logs `Mail Hawk version <tag> (tags: ..., commit: ..., branch: ...)` at startup,
   using `git.closest.tag.name` → `git.commit.id.describe` → pom version as fallback.