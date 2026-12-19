/*---------------------------------------------------------------------------*
 * Copyright (c) 2026 Musarubra, LLC - All Rights Reserved.                  *
 *---------------------------------------------------------------------------*/

package com.opendxl.databus.credential;

import org.junit.Assert;
import org.junit.Test;

/**
 * Unit tests for SASL credential JAAS configuration escaping.
 */
public class SSLSaslCredentialTest {

    @Test
    public void testPlainCredentialEscapesQuotesAndBackslashes() {
        SSLSaslPlainCredential cred = new SSLSaslPlainCredential(
                "trust.jks", "tpw", "user\"name", "pa\\ss\"word");
        String jaas = (String) cred.getCredentialConfig().get("sasl.jaas.config");
        Assert.assertTrue(jaas.contains("username=\"user\\\"name\""));
        Assert.assertTrue(jaas.contains("password=\"pa\\\\ss\\\"word\""));
    }

    @Test
    public void testScramCredentialEscapesQuotesAndBackslashes() {
        SSLSaslScramSHA512Credential cred = new SSLSaslScramSHA512Credential(
                "trust.jks", "tpw", "user\\1", "pw\"2");
        String jaas = (String) cred.getCredentialConfig().get("sasl.jaas.config");
        Assert.assertTrue(jaas.contains("username=\"user\\\\1\""));
        Assert.assertTrue(jaas.contains("password=\"pw\\\"2\""));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPlainCredentialRejectsNewline() {
        new SSLSaslPlainCredential("trust.jks", "tpw", "user\nadmin", "pw");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testScramCredentialRejectsCarriageReturn() {
        new SSLSaslScramSHA512Credential("trust.jks", "tpw", "user", "pw\rinjected");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testPlainCredentialRejectsNull() {
        new SSLSaslPlainCredential("trust.jks", "tpw", null, "pw");
    }
}
