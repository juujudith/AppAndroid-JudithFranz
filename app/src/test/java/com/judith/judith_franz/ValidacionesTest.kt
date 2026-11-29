package com.judith.judith_franz

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesTest {

    @Test
    fun dominioDeUnaLetra_no_es_valido() {
        assertFalse(esEmailValido("a@b.c"))
    }

    @Test
    fun emailConEspacios_no_es_valido() {
        assertFalse(esEmailValido("a b@c.com"))
        assertFalse(esEmailValido(" a@b.com "))
    }

    @Test
    fun emailCorto_es_valido() {
        assertTrue(esEmailValido("a@b.com"))
    }

    @Test
    fun emailVacio_no_es_valido() {
        assertFalse(esEmailValido(""))
    }
}
