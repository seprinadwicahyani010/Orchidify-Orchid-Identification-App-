package com.example.orchidify.ui

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.orchidify.R
import com.example.orchidify.databinding.ActivityResultBinding

class ResultActivity : AppCompatActivity() {
    private lateinit var binding: ActivityResultBinding
    private val tag = "ResultActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.apply {
            statusBarColor = getColor(R.color.primary_color)
        }

        setupUI()
        showResults()
    }

    private fun setupUI() {
        binding.apply {
            toolbar.setNavigationOnClickListener { finish() }
            backButton.setOnClickListener { finish() }

            intent.getStringExtra(EXTRA_IMAGE_URI)?.let { uri ->
                resultImage.setImageURI(Uri.parse(uri))
                Log.d(tag, "Image loaded: $uri")
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun showResults() {
        val results = intent.getFloatArrayExtra(EXTRA_RESULTS)

        if (results == null) {
            val errorMsg = "Error: No results available"
            Log.e(tag, errorMsg)
            binding.resultText.text = errorMsg
            return
        }

        try {
            Log.d(tag, "Raw model output: ${results.contentToString()}")

            val maxIndex = results.indices.maxByOrNull { results[it] } ?: 0
            val confidence = results[maxIndex] * 100

            if (confidence < 80) {
                binding.apply {
                    errorContainer.visibility = View.VISIBLE
                    errorExplanationCard.visibility = View.VISIBLE
                    descriptionCard.visibility = View.GONE
                    akurasiContainer.visibility = View.GONE
                }
                return
            }

            binding.apply {
                errorContainer.visibility = View.GONE
                errorExplanationCard.visibility = View.GONE
                descriptionCard.visibility = View.VISIBLE

                val orchidType = getOrchidType(maxIndex)
                resultText.text = """
                    Jenis Anggrek: $orchidType
                    Tingkat Akurasi: ${String.format("%.1f%%", confidence)}
                """.trimIndent()
                showOrchidDescription(orchidType)
            }

        } catch (e: Exception) {
            val errorMsg = "Error analyzing results: ${e.message}"
            Log.e(tag, errorMsg, e)
            binding.resultText.text = errorMsg
        }
    }


    private fun getOrchidType(index: Int) = when (index) {
        0 -> "Bulbophyllum"
        1 -> "Cymbidium"
        2 -> "Dendrobium"
        3 -> "Phalaenopsis"
        4 -> "Vanda"
        else -> "Tidak Diketahui"
    }

    private fun showOrchidDescription(orchidType: String) {
        val (description, characteristics) = when (orchidType) {
            "Bulbophyllum" -> Pair(
                "Bulbophyllum adalah salah satu genus anggrek terbesar di dunia yang" +
                        " memiliki beragam bentuk dan warna. Keunikan bunga ini terletak " +
                        "pada bentuknya yang tidak biasa dan sering kali menyerupai struktur " +
                        "serangga. Beberapa spesies memiliki aroma yang khas, mulai dari harum" +
                        " manis hingga bau menyengat, yang berfungsi untuk menarik serangga" +
                        " penyerbuk tertentu.",

                "Karakteristik:\n" +
                        "• Memiliki pseudobulb (umbi semu) yang khas\n" +
                        "• Bunga bervariasi dalam ukuran dan warna\n" +
                        "• Beberapa spesies memiliki aroma yang khas\n" +
                        "• Tumbuh baik pada media dengan drainase yang baik\n" +
                        "• Menyukai kelembaban tinggi"
            )

            "Cymbidium" -> Pair(
                "Cymbidium, atau anggrek tanah, dikenal dengan bunga-bunganya " +
                        "yang besar, kuat, dan tahan lama. Keunikan Cymbidium adalah" +
                        " kelopak dan sepalnya yang tebal dengan tekstur lilin, memberikan" +
                        " kesan bunga yang berkelas. Bunganya sering memiliki corak garis" +
                        " atau bintik yang menambah daya tarik visualnya.",

                "Karakteristik:\n" +
                        "• Bunga berukuran besar dan tahan lama\n" +
                        "• Batang berbentuk bulat panjang\n" +
                        "• Daun panjang dan tebal\n" +
                        "• Dapat berbunga beberapa kali dalam setahun\n" +
                        "• Cocok ditanam di dataran tinggi"
            )

            "Dendrobium" -> Pair(
                "Dendrobium adalah anggrek yang sangat populer dengan berbagai macam" +
                        " warna dan pola. Dendrobium memiliki bunga yang tumbuh berkelompok" +
                        " di sepanjang batang rampingnya, sering kali menghasilkan tampilan " +
                        "yang lebat dan elegan. Keunikan anggrek ini adalah variasi warna dan " +
                        "pola bunganya yang luar biasa, seperti garis-garis kontras atau kombinasi" +
                        " warna yang mencolok, menjadikannya favorit untuk kolektor dan penghobi.",

                "Karakteristik:\n" +
                        "• Batang tegak atau menggantung\n" +
                        "• Bunga berkelompok atau tunggal\n" +
                        "• Warna bunga sangat bervariasi\n" +
                        "• Mudah beradaptasi\n" +
                        "• Perawatan relatif mudah"
            )

            "Phalaenopsis" -> Pair(
                "Phalaenopsis, atau anggrek bulan, memiliki bunga yang menyerupai kupu-kupu" +
                        " yang sedang terbang. Keunikan anggrek ini terletak pada bentuk kelopak" +
                        " dan bibir bunganya yang simetris sempurna, serta kemampuan bunganya untuk" +
                        " bertahan hingga beberapa bulan. Warna-warnanya yang lembut dan elegan menjadikannya" +
                        " simbol keindahan dan kesederhanaan",

                "Karakteristik:\n" +
                        "• Bunga berbentuk seperti kupu-kupu\n" +
                        "• Masa berbunga panjang (2-6 bulan)\n" +
                        "• Tidak memiliki pseudobulb\n" +
                        "• Daun tebal dan berdaging\n" +
                        "• Cocok sebagai tanaman indoor"
            )

            "Vanda" -> Pair(
                "Vanda dikenal dengan bunga-bunganya yang besar, berwarna cerah, dan bercorak unik. " +
                        "Keunikan Vanda terletak pada pola bunganya yang menyerupai mozaik atau jaring-jaring, " +
                        "terutama pada spesies tertentu. Anggrek ini tumbuh menggantung dan memerlukan" +
                        " banyak cahaya serta kelembaban tinggi. Vanda sering digunakan untuk dekorasi karena" +
                        " keindahan bunganya yang unik.",

                "Karakteristik:\n" +
                        "• Bunga berukuran besar dan warna mencolok\n" +
                        "• Akar udara yang panjang dan kuat\n" +
                        "• Tumbuh tegak\n" +
                        "• Menyukai cahaya matahari langsung\n" +
                        "• Membutuhkan kelembaban tinggi"
            )

            else -> Pair(
                "Informasi tidak tersedia untuk jenis anggrek ini.",
                "Karakteristik tidak tersedia."
            )
        }

        binding.apply {
            descriptionText.text = description
            characteristicsText.text = characteristics
        }
    }

    companion object {
        const val EXTRA_IMAGE_URI = "extra_image_uri"
        const val EXTRA_RESULTS = "extra_results"
        const val EXTRA_INFERENCE_TIME = "extra_inference_time"
    }
}