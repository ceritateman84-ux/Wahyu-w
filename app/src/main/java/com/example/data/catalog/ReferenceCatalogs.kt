package com.example.data.catalog

data class DictionaryEntry(
    val istilah: String,
    val kategori: String,
    val definisi: String,
    val rujukan: String
)

data class YurisprudensiEntry(
    val id: String,
    val nomorPutusan: String,
    val tahun: String,
    val lembaga: String,
    val kategori: String,
    val kaidahHukum: String,
    val ringkasan: String
)

data class LegalTemplateEntry(
    val id: String,
    val judul: String,
    val kategori: String,
    val deskripsi: String,
    val sektor: String = "Perorangan",
    val varian: String = "Standar Lengkap",
    val dasarHukum: String = "KUHPerdata",
    private val templateIndex: Int = -1
) {
    val isiTemplate: String
        get() = if (templateIndex >= 0) {
            TemplateLibraryEngine.renderContent(templateIndex)
        } else {
            "$judul\nDasar Hukum: $dasarHukum\n\n$deskripsi"
        }

    fun render(values: Map<String, String>, firmName: String): String =
        if (templateIndex >= 0) {
            TemplateLibraryEngine.renderContent(templateIndex, values, firmName)
        } else {
            isiTemplate
        }
}

object DictionaryCatalog {
    val entries = listOf(
        DictionaryEntry("Wanprestasi", "Perdata", "Keadaan di mana debitur tidak memenuhi prestasi, terlambat memenuhi, atau memenuhi tidak sebagaimana mestinya berdasarkan perjanjian.", "Pasal 1238 & 1243 KUHPerdata"),
        DictionaryEntry("Perbuatan Melawan Hukum (PMH)", "Perdata", "Tiap perbuatan melanggar hukum yang membawa kerugian kepada orang lain dan mewajibkan pelaku mengganti kerugian tersebut.", "Pasal 1365 KUHPerdata"),
        DictionaryEntry("Force Majeure (Overmacht)", "Perdata", "Keadaan memaksa di luar kendali para pihak yang menghalangi pemenuhan kewajiban kontraktual tanpa kesalahan debitur.", "Pasal 1244 & 1245 KUHPerdata"),
        DictionaryEntry("Somasi", "Litigasi", "Teguran atau pernyataan lalai secara tertulis kepada debitur agar segera melaksanakan kewajiban dalam jangka waktu tertentu.", "Pasal 1238 KUHPerdata"),
        DictionaryEntry("Eksepsi", "Litigasi", "Tangkisan atau jawaban Tergugat yang tidak langsung mengenai pokok perkara, misalnya kompetensi absolut atau relatif.", "Pasal 133, 134, 136 HIR"),
        DictionaryEntry("Rekonvensi", "Litigasi", "Gugatan balik yang diajukan Tergugat terhadap Penggugat dalam perkara yang sama untuk efisiensi peradilan.", "Pasal 132a HIR"),
        DictionaryEntry("Replik & Duplik", "Litigasi", "Tanggapan Penggugat atas jawaban Tergugat (replik), diikuti tanggapan balik Tergugat atas replik (duplik).", "Praktik Hukum Acara Perdata"),
        DictionaryEntry("Sita Jaminan (Conservatoir Beslag)", "Litigasi", "Penyitaan atas barang milik Tergugat sebelum putusan berkekuatan hukum tetap agar objek gugatan tidak dialihkan.", "Pasal 227 HIR / Pasal 261 RBg"),
        DictionaryEntry("Nebis in Idem", "Acara", "Asas yang melarang perkara yang sama dengan pihak, objek, dan materi serupa diadili untuk kedua kalinya.", "Pasal 1917 KUHPerdata"),
        DictionaryEntry("Ultra Petita", "Acara", "Putusan hakim yang mengabulkan melebihi atau hal yang tidak diminta dalam petitum surat gugatan.", "Pasal 178 ayat (3) HIR"),
        DictionaryEntry("Inkracht van Gewijsde", "Acara", "Putusan pengadilan yang telah memperoleh kekuatan hukum tetap karena tidak lagi ditempuh upaya hukum biasa.", "KUHAP & Hukum Acara Perdata"),
        DictionaryEntry("Kasasi", "Acara", "Upaya hukum biasa ke Mahkamah Agung untuk membatalkan putusan karena salah menerapkan hukum atau melanggar syarat formil.", "UU Mahkamah Agung"),
        DictionaryEntry("Peninjauan Kembali (PK)", "Acara", "Upaya hukum luar biasa terhadap putusan berkekuatan hukum tetap berdasarkan alasan khusus seperti novum.", "Pasal 67 UU MA / Pasal 263 KUHAP"),
        DictionaryEntry("Akta Otentik", "Kenotariatan", "Akta yang dibuat oleh atau di hadapan pejabat umum yang berwenang dengan bentuk yang ditetapkan undang-undang.", "Pasal 1868 KUHPerdata & UU JN"),
        DictionaryEntry("Cessie", "Perdata", "Pengalihan piutang atas nama dan benda tak bertubuh lainnya melalui akta otentik atau di bawah tangan.", "Pasal 613 KUHPerdata"),
        DictionaryEntry("Subrogasi", "Perdata", "Penggantian hak-hak kreditur oleh pihak ketiga yang telah melunasi pembayaran kepada kreditur.", "Pasal 1400 KUHPerdata"),
        DictionaryEntry("Jaminan Fidusia", "Jaminan", "Pengalihan hak kepemilikan suatu benda atas dasar kepercayaan dengan ketentuan benda tetap dalam penguasaan pemilik.", "UU No. 42 Tahun 1999"),
        DictionaryEntry("Hak Tanggungan", "Jaminan", "Hak jaminan yang dibebankan pada hak atas tanah untuk pelunasan utang tertentu dengan kedudukan preferen.", "UU No. 4 Tahun 1996"),
        DictionaryEntry("Piercing the Corporate Veil", "Korporasi", "Penerobosan prinsip tanggung jawab terbatas pemegang saham/direksi apabila terjadi penyalahgunaan badan hukum.", "Pasal 3 ayat (2) UU PT"),
        DictionaryEntry("Legal Due Diligence (LDD)", "Korporasi", "Audit hukum menyeluruh terhadap dokumen dan kepatuhan suatu perusahaan sebelum transaksi bisnis strategis.", "Praktik Hukum Korporasi"),
        DictionaryEntry("Legal Standing", "Konstitusi", "Kedudukan hukum yang sah bagi pihak tertentu untuk mengajukan permohonan atau gugatan di pengadilan.", "Pasal 51 UU MK"),
        DictionaryEntry("Judicial Review", "Konstitusi", "Pengujian peraturan perundang-undangan oleh Mahkamah Konstitusi (terhadap UUD) atau Mahkamah Agung (di bawah UU).", "Pasal 24A & 24C UUD 1945"),
        DictionaryEntry("Restorative Justice", "Pidana", "Penyelesaian perkara pidana dengan melibatkan pelaku, korban, dan keluarga untuk pemulihan keadaan semula.", "Perpol 8/2021 & Perja 15/2020"),
        DictionaryEntry("Asas Pacta Sunt Servanda", "Perdata", "Perjanjian yang dibuat secara sah berlaku sebagai undang-undang bagi pihak-pihak yang membuatnya.", "Pasal 1338 ayat (1) KUHPerdata")
    )
}

object YurisprudensiCatalog {
    val entries = listOf(
        YurisprudensiEntry(
            id = "yr_1",
            nomorPutusan = "Putusan MA No. 1226 K/Pdt/2001",
            tahun = "2001",
            lembaga = "Mahkamah Agung",
            kategori = "Perdata",
            kaidahHukum = "Sengketa mengenai suatu objek yang pernah diputus dan telah berkekuatan hukum tetap berlaku asas nebis in idem.",
            ringkasan = "Menegaskan kesamaan pokok perkara dan objek sengketa menjadi ukuran utama penerapan nebis in idem meskipun terdapat perbedaan susunan pihak."
        ),
        YurisprudensiEntry(
            id = "yr_2",
            nomorPutusan = "Putusan MA No. 4 K/Rup/1958",
            tahun = "1958",
            lembaga = "Mahkamah Agung",
            kategori = "Perdata",
            kaidahHukum = "Syarat mutlak sahnya suatu perjanjian wajib memenuhi Pasal 1320 KUHPerdata termasuk sebab yang halal.",
            ringkasan = "Perjanjian yang bertentangan dengan ketertiban umum atau kesusilaan dinyatakan batal demi hukum sejak semula."
        ),
        YurisprudensiEntry(
            id = "yr_3",
            nomorPutusan = "Putusan MA No. 3191 K/Pdt/1984",
            tahun = "1984",
            lembaga = "Mahkamah Agung",
            kategori = "Pertanahan",
            kaidahHukum = "Jual beli tanah yang dilakukan di hadapan PPAT dengan iktikad baik mendapat perlindungan hukum.",
            ringkasan = "Pembeli yang memeriksa sertifikat dan menguasai objek secara nyata dikualifikasikan sebagai pembeli beriktikad baik."
        ),
        YurisprudensiEntry(
            id = "yr_4",
            nomorPutusan = "Putusan MA No. 251 K/Sip/1958",
            tahun = "1958",
            lembaga = "Mahkamah Agung",
            kategori = "Litigasi",
            kaidahHukum = "Gugatan yang tidak jelas dasar hukum dan objeknya (obscuur libel) harus dinyatakan tidak dapat diterima.",
            ringkasan = "Menjadi rujukan utama penyusunan eksepsi gugatan kabur apabila batas, luas, atau identitas objek tanah tidak terurai konsisten."
        ),
        YurisprudensiEntry(
            id = "yr_5",
            nomorPutusan = "Putusan MK No. 18/PUU-XVII/2019",
            tahun = "2019",
            lembaga = "Mahkamah Konstitusi",
            kategori = "Jaminan",
            kaidahHukum = "Eksekusi jaminan fidusia wajib didasarkan kesepakatan cedera janji atau putusan pengadilan yang berkekuatan hukum tetap.",
            ringkasan = "Mencegah penarikan sepihak objek jaminan fidusia oleh kreditur tanpa prosedur hukum atau penyerahan sukarela debitur."
        ),
        YurisprudensiEntry(
            id = "yr_6",
            nomorPutusan = "Putusan MK No. 69/PUU-XIII/2015",
            tahun = "2015",
            lembaga = "Mahkamah Konstitusi",
            kategori = "Kenotariatan",
            kaidahHukum = "Perjanjian perkawinan dapat dibuat baik sebelum maupun selama ikatan perkawinan berlangsung.",
            ringkasan = "Memberikan fleksibilitas hukum bagi pasangan WNI dan campuran terkait pemisahan harta selama perkawinan melalui akta notaris."
        ),
        YurisprudensiEntry(
            id = "yr_7",
            nomorPutusan = "Putusan MA No. 394 K/Pdt/1984",
            tahun = "1984",
            lembaga = "Mahkamah Agung",
            kategori = "Perdata",
            kaidahHukum = "Hakim tidak dapat mengabulkan tuntutan yang tidak diminta atau melebihi petitum gugatan.",
            ringkasan = "Menegakkan larangan ultra petita dalam hukum acara perdata sebagai bentuk perlindungan hak membela diri Tergugat."
        ),
        YurisprudensiEntry(
            id = "yr_8",
            nomorPutusan = "Putusan MA No. 1072 K/Pdt/2019",
            tahun = "2019",
            lembaga = "Mahkamah Agung",
            kategori = "Korporasi",
            kaidahHukum = "Tindakan direksi yang mematuhi itikad baik, kehati-hatian, dan bebas benturan kepentingan dilindungi Business Judgment Rule.",
            ringkasan = "Kerugian bisnis murni tanpa pelanggaran hukum atau kelalaian berat tidak serta-merta menjadi tanggung jawab pribadi direksi."
        ),
        YurisprudensiEntry(
            id = "yr_9",
            nomorPutusan = "Putusan MA No. 554 K/Pid/2010",
            tahun = "2010",
            lembaga = "Mahkamah Agung",
            kategori = "Pidana",
            kaidahHukum = "Sengketa yang murni bersumber dari perjanjian keperdataan tidak dapat dipaksakan sebagai tindak pidana penipuan.",
            ringkasan = "Membedakan secara tegas antara wanprestasi (ketidakmampuan membayar setelah kontrak) dan tipu muslihat awal dalam penipuan."
        ),
        YurisprudensiEntry(
            id = "yr_10",
            nomorPutusan = "Putusan MK No. 46/PUU-VIII/2010",
            tahun = "2010",
            lembaga = "Mahkamah Konstitusi",
            kategori = "Keluarga",
            kaidahHukum = "Anak yang lahir di luar perkawinan memiliki hubungan perdata dengan ibu dan ayah biologisnya apabila terbukti secara ilmiah.",
            ringkasan = "Memperluas perlindungan hak keperdataan anak melalui pembuktian ilmu pengetahuan dan teknologi."
        )
    )
}

object TemplateCatalog {
    val totalCount: Int get() = TemplateLibraryEngine.totalCount
    val categories: List<String> get() = TemplateLibraryEngine.categories
    val sectors: List<TemplateSector> get() = TemplateLibraryEngine.sectors

    val entries: List<LegalTemplateEntry> by lazy {
        List(TemplateLibraryEngine.totalCount) { idx ->
            val (arch, sector, posture) = TemplateLibraryEngine.decompose(idx)
            LegalTemplateEntry(
                id = TemplateLibraryEngine.buildId(idx),
                judul = "${arch.title} (${sector.label} — ${posture.label})",
                kategori = arch.category,
                deskripsi = "${arch.summary} • ${arch.dasarHukum}",
                sektor = sector.label,
                varian = posture.label,
                dasarHukum = arch.dasarHukum,
                templateIndex = idx
            )
        }
    }

    private val byIdMap: Map<String, LegalTemplateEntry> by lazy {
        entries.associateBy { it.id }
    }

    fun byId(id: String): LegalTemplateEntry? {
        byIdMap[id]?.let { return it }
        val idx = TemplateLibraryEngine.parseIndex(id) ?: return null
        return entries.getOrNull(idx)
    }

    fun filter(
        query: String = "",
        category: String? = null,
        sector: String? = null,
        favoriteIds: Set<String> = emptySet(),
        favoritesOnly: Boolean = false
    ): List<LegalTemplateEntry> {
        val q = query.trim().lowercase()
        return entries.filter { item ->
            if (favoritesOnly && !favoriteIds.contains(item.id)) return@filter false
            if (category != null && item.kategori != category) return@filter false
            if (sector != null && item.sektor != sector) return@filter false
            if (q.isEmpty()) return@filter true
            item.judul.lowercase().contains(q) ||
                item.deskripsi.lowercase().contains(q) ||
                item.kategori.lowercase().contains(q) ||
                item.sektor.lowercase().contains(q) ||
                item.varian.lowercase().contains(q) ||
                item.id.lowercase().contains(q)
        }
    }
}
