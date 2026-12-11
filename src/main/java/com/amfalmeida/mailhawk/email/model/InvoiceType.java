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
 */
public record InvoiceType(String type, String fromEmail, String recipientEmail, String name, String nif) { }
