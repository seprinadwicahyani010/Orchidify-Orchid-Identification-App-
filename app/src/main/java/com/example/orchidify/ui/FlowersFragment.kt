package com.example.orchidify.ui

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.orchidify.R
import com.example.orchidify.adapter.OrchidAdapter
import com.example.orchidify.data.Orchid
import com.example.orchidify.databinding.FragmentFlowersBinding

class FlowersFragment : Fragment() {
    private var _binding: FragmentFlowersBinding? = null
    private val binding get() = _binding!!

    private val orchids = listOf(
        Orchid(
            id = 1,
            name = "Bulbophyllum",
            description = "Bulbophyllum adalah salah satu genus anggrek terbesar di dunia yang " +
                    "memiliki beragam bentuk dan warna. Keunikan bunga ini terletak pada bentuknya " +
                    "yang tidak biasa dan sering kali menyerupai struktur serangga. Beberapa spesies " +
                    "memiliki aroma yang khas, mulai dari harum manis hingga bau menyengat, yang berfungsi" +
                    " untuk menarik serangga penyerbuk tertentu.",
            karakteristik = "Bulbophyllum dapat ditemukan di berbagai daerah tropis di Asia Tenggara, Afrika, " +
                    "dan Amerika Selatan. Anggrek ini biasanya tumbuh di hutan hujan tropis pada ketinggian " +
                    "rendah hingga menengah. Habitatnya meliputi batang pohon, bebatuan lembab, atau tanah " +
                    "dengan kelembapan tinggi dan pencahayaan rendah hingga sedang.",
            imageUrl = R.drawable.bulbophyllum
        ),
        Orchid(
            id = 2,
            name = "Cymbidium",
            description = "Cymbidium, atau anggrek tanah, dikenal dengan bunga-bunganya yang besar," +
                    " kuat, dan tahan lama. Keunikan Cymbidium adalah kelopak dan sepalnya yang tebal " +
                    "dengan tekstur lilin, memberikan kesan bunga yang berkelas. Bunganya sering memiliki" +
                    " corak garis atau bintik yang menambah daya tarik visualnya.",
            karakteristik = "Cymbidium berasal dari daerah Asia Timur seperti Tiongkok, Jepang, dan Himalaya." +
                    " Anggrek ini sering ditemukan di habitat pegunungan dengan iklim sejuk. Cymbidium tumbuh di " +
                    "tanah hutan atau sebagai epifit pada pohon dengan sinar matahari yang tersebar dan suhu yang" +
                    " dingin.",
            imageUrl = R.drawable.cymbidium
        ),
        Orchid(
            id = 3,
            name = "Dendrobium",
            description = "Dendrobium adalah anggrek yang sangat populer dengan berbagai macam warna dan pola." +
                    " Dendrobium memiliki bunga yang tumbuh berkelompok di sepanjang batang rampingnya, " +
                    "sering kali menghasilkan tampilan yang lebat dan elegan. Keunikan anggrek ini adalah " +
                    "variasi warna dan pola bunganya yang luar biasa, seperti garis-garis kontras atau kombinasi" +
                    " warna yang mencolok, menjadikannya favorit untuk kolektor dan penghobi.",
            karakteristik = "Dendrobium tersebar luas di wilayah tropis Asia, Australia, dan Pasifik. Anggrek " +
                    "ini dapat ditemukan pada berbagai habitat, mulai dari dataran rendah yang lembap hingga " +
                    "pegunungan dengan udara yang lebih dingin. Beberapa spesies tumbuh sebagai epifit di" +
                    " pepohonan atau litofit di bebatuan.",
            imageUrl = R.drawable.dendrobium
        ),
        Orchid(
            id = 4,
            name = "Phalaeonopsis",
            description = "Phalaenopsis, atau anggrek bulan, memiliki bunga yang menyerupai kupu-kupu yang " +
                    "sedang terbang. Keunikan anggrek ini terletak pada bentuk kelopak dan bibir bunganya" +
                    " yang simetris sempurna, serta kemampuan bunganya untuk bertahan hingga beberapa bulan." +
                    " Warna-warnanya yang lembut dan elegan menjadikannya simbol keindahan dan kesederhanaan.",
            karakteristik = "Phalaenopsis, atau anggrek bulan, berasal dari wilayah Asia Tenggara, termasuk Indonesia, " +
                    "Filipina, dan Malaysia. Habitatnya meliputi hutan tropis dataran rendah dengan kelembapan tinggi " +
                    "dan pencahayaan rendah. Anggrek ini tumbuh sebagai epifit di batang atau cabang pohon dengan " +
                    "lingkungan yang hangat dan teduh.",
            imageUrl = R.drawable.phalaenopsis
        ),
        Orchid(
            id = 5,
            name = "Vanda",
            description = "Vanda dikenal dengan bunga-bunganya yang besar, berwarna cerah, " +
                    "dan bercorak unik. Keunikan Vanda terletak pada pola bunganya yang menyerupai" +
                    " mozaik atau jaring-jaring, terutama pada spesies tertentu. Anggrek ini tumbuh" +
                    " menggantung dan memerlukan banyak cahaya serta kelembaban tinggi. Vanda sering" +
                    " digunakan untuk dekorasi karena keindahan bunganya yang unik.",
            karakteristik = "Vanda tumbuh di wilayah tropis Asia Selatan, Asia Tenggara, dan sebagian " +
                    "Australia. Habitat alaminya adalah hutan tropis dengan kelembapan tinggi. Anggrek ini " +
                    "biasanya tumbuh sebagai epifit pada pohon yang terkena banyak cahaya matahari langsung, " +
                    "tetapi tetap memerlukan kelembapan udara yang cukup tinggi.",
            imageUrl = R.drawable.vanda
        )
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFlowersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        binding.rvOrchids.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = OrchidAdapter(orchids) { orchid ->
                val intent = Intent(requireContext(), OrchidDetailActivity::class.java).apply {
                    putExtra("ORCHID_DATA", orchid)
                }
                startActivity(intent)
                requireActivity().overridePendingTransition(
                    R.transition.slide_up,
                    R.transition.slide_down
                )
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}