package com.amfalmeida.mailhawk.email.model;

/**
 * An invoice type from the Sheets config tab.
 *
 * @param type           invoice type, e.g. "water"
 * @param fromEmail      sender address of the entity
 * @param recipientEmail destination (TO) address that receives this entity's invoices; tells apart configs that share
 *                       a NIF. Empty when the config doesn't set one.
 * @param name           entity name
 * @param nif            entity NIF
 * @param customerNif    customer NIF (the buyer) this config is for; tells apart configs that share a NIF. Empty when
 *                       the config doesn't set one.
 * @param local          the local the invoices are booked under in the invoices sheet; empty when not set
 */
public record InvoiceType(
    String type,
    String fromEmail,
    String recipientEmail,
    String name,
    String nif,
    String customerNif,
    String local
) {

    /** A config without a customer NIF or a local. */
    public InvoiceType(
            final String type,
            final String fromEmail,
            final String recipientEmail,
            final String name,
            final String nif) {
        this(type, fromEmail, recipientEmail, name, nif, "", "");
    }
}
