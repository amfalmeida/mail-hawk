package com.amfalmeida.mailhawk.service;

import com.amfalmeida.mailhawk.email.model.InvoiceType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SheetsServicePickConfigTest {

    private static final InvoiceType WATER =
        new InvoiceType("water", "", "billing@water.pt", "Water Co", "123456789", "", "");
    private static final InvoiceType WATER_SHOP =
        new InvoiceType("shop", "", "loja@water.pt", "Water Shop", "123456789", "", "");

    @Test
    void singleConfigIsUsedWhateverTheInvoiceAddresses() {
        assertEquals(Optional.of(WATER), SheetsService.pickConfig(List.of(WATER), "other@mail.pt", "999"));
        assertEquals(Optional.of(WATER), SheetsService.pickConfig(List.of(WATER), "", ""));
    }

    @Test
    void sharedNifUsesTheConfigWhoseRecipientEmailMatches() {
        final List<InvoiceType> candidates = List.of(WATER, WATER_SHOP);

        assertEquals(Optional.of(WATER_SHOP), SheetsService.pickConfig(candidates, "loja@water.pt", ""));
        assertEquals(Optional.of(WATER), SheetsService.pickConfig(candidates, "billing@water.pt", ""));
    }

    @Test
    void recipientMatchIgnoresCaseAndSurroundingSpaces() {
        assertEquals(Optional.of(WATER_SHOP),
            SheetsService.pickConfig(List.of(WATER, WATER_SHOP), "  LOJA@Water.PT ", ""));
    }

    @Test
    void sharedNifUsesTheConfigWhoseCustomerNifMatches() {
        final InvoiceType forCustomerA = new InvoiceType("water", "", "", "Water A", "123456789", "111111111", "");
        final InvoiceType forCustomerB = new InvoiceType("water", "", "", "Water B", "123456789", "222222222", "");

        assertEquals(Optional.of(forCustomerB),
            SheetsService.pickConfig(List.of(forCustomerA, forCustomerB), "", "222222222"));
    }

    @Test
    void sharedNifWithNoMatchingKeyChoosesNothing() {
        final List<InvoiceType> candidates = List.of(WATER, WATER_SHOP);

        assertTrue(SheetsService.pickConfig(candidates, "other@mail.pt", "").isEmpty());
        assertTrue(SheetsService.pickConfig(candidates, "", "").isEmpty());
        assertTrue(SheetsService.pickConfig(candidates, null, null).isEmpty());
    }

    @Test
    void sharedNifWithoutKeysUsesTheFirstConfig() {
        final InvoiceType first = new InvoiceType("water", "", "", "Water Co", "123456789");
        final InvoiceType second = new InvoiceType("shop", "", "", "Water Shop", "123456789");

        assertEquals(Optional.of(first),
            SheetsService.pickConfig(List.of(first, second), "loja@water.pt", "999"));
        assertEquals(Optional.of(first), SheetsService.pickConfig(List.of(first, second), "", ""));
    }

    @Test
    void sharedNifWithSomeKeysAndNoMatchChoosesNothing() {
        final InvoiceType withoutKeys = new InvoiceType("other", "", "", "Other", "123456789");

        assertTrue(SheetsService.pickConfig(List.of(WATER, withoutKeys), "loja@water.pt", "").isEmpty());
    }

    @Test
    void noCandidatesChoosesNothing() {
        assertTrue(SheetsService.pickConfig(List.of(), "billing@water.pt", "").isEmpty());
    }
}
