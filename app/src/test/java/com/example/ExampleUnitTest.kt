package com.example

import com.example.model.PictogramSignCatalog
import com.example.model.SignTranslationToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `translateToPictograms matches bigrams and accents cleanly`() {
        val result = PictogramSignCatalog.translateToPictograms("Hola, por favor necesito ir al baño y agua")
        val ids = result.map { it.id }
        assertTrue(ids.contains("pic_hola"))
        assertTrue(ids.contains("pic_por_favor"))
        assertTrue(ids.contains("pic_bano"))
        assertTrue(ids.contains("pic_agua"))
    }

    @Test
    fun `translateToSignSequence combines word signs and dactylology with enie`() {
        val tokens = PictogramSignCatalog.translateToSignSequence("Hola Niño gracias")
        assertEquals(3, tokens.size)
        assertTrue(tokens[0] is SignTranslationToken.WordSign)
        val dactyl = tokens[1] as SignTranslationToken.DactylSpelling
        assertEquals(listOf('N', 'I', 'Ñ', 'O'), dactyl.letters)
        assertTrue(tokens[2] is SignTranslationToken.WordSign)
    }
}
