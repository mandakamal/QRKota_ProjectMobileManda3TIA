package com.qrkota.pekanbaru

import com.google.zxing.*
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.oned.Code128Writer
import com.qrkota.pekanbaru.data.FacilityRepository as Repo
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class BehaviorTest {
    @Test fun validInputs() {
        assertEquals(5,Repo.all.map { it.id }.distinct().size)
        Repo.all.forEach {
            assertEquals(it,Repo.resolve("  "+it.id.uppercase()+" "))
            assertEquals(it,Repo.resolve(it.name.lowercase()))
        }
    }

    @Test fun suggestionValidation() {
        assertTrue(FacilitySuggestion.validName("Taman Kota"))
        assertTrue(FacilitySuggestion.validLocation("Jl. Diponegoro, Pekanbaru"))
        assertFalse(FacilitySuggestion.validName(" "))
        assertFalse(FacilitySuggestion.validLocation("  "))
        assertFalse(FacilitySuggestion.validName("a".repeat(101)))
        assertEquals("jembatan-siak", Repo.resolve("Jembatan Siak")?.id)
    }

    @Test fun rejectInvalid() {
        listOf("", "  ","https://example.org/taman-kota","unknown","taman").forEach {
            assertNull(Repo.resolve(it))
        }
    }

    @Test fun realQrFixtures() {
        val files = File("../Dokumentasi_Versi_Awal/QR_Test").listFiles()!!.filter { it.extension == "png" }
        val ids = files.map {
            // ImageIO tersedia di JVM penguji, tidak di android.jar saat kompilasi Kotlin.
            val image = Class.forName("javax.imageio.ImageIO").getMethod("read",File::class.java).invoke(null,it)
            val type = image.javaClass
            val w = type.getMethod("getWidth").invoke(image) as Int
            val h = type.getMethod("getHeight").invoke(image) as Int
            val rgb = type.methods.first { method -> method.name == "getRGB" && method.parameterCount == 7 }
                .invoke(image,0,0,w,h,null,0,w) as IntArray
            val source = RGBLuminanceSource(w,h,rgb)
            val result = MultiFormatReader().decode(BinaryBitmap(HybridBinarizer(source)))
            assertEquals(BarcodeFormat.QR_CODE,result.barcodeFormat)
            requireNotNull(Repo.resolve(result.text)).id
        }
        assertEquals(Repo.all.map { it.id }.sorted(),ids.sorted())
    }

    @Test fun barcode128() {
        val matrix = Code128Writer().encode("taman-kota", BarcodeFormat.CODE_128,500,150)
        val pixels = IntArray(75000) { if (matrix[it%500,it/500]) 0 else 0xffffff }
        val source = RGBLuminanceSource(500,150,pixels)
        val code = MultiFormatReader().decode(BinaryBitmap(HybridBinarizer(source)))
        assertEquals("taman-kota",Repo.resolve(code.text)?.id)
    }

    @Test fun modelHoldout() {
        val model = File("src/main/assets/intent.tsv").reader().use { IntentModel(it) }
        val cases = File("../ml/evaluasi.tsv").readLines()
        assertEquals(20,cases.size)
        cases.forEach {
            val (query,expected) = it.split('\t')
            assertEquals(query,expected,model.predict(query)?.first)
        }
        assertNull(model.predict("xyzzzzz"))
        assertNull(model.predict(""))
    }
}
