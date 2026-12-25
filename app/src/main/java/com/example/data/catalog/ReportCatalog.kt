package com.example.data.catalog

data class PraktisiInfo(
    val id: String,
    val nama: String,
    val deskripsi: String
)

data class ReportField(
    val key: String,
    val label: String,
    val hint: String,
    val required: Boolean = false,
    val multiline: Boolean = false
)

data class ReportType(
    val id: String,
    val nama: String,
    val deskripsi: String,
    val praktisiIds: List<String>,
    val kategori: String,
    val fields: List<ReportField>,
    val instruksiSistem: String
)

object ReportCatalog {
    val praktisiList = listOf(
        PraktisiInfo(
            id = "advokat",
            nama = "Advokat & Litigasi",
            deskripsi = "Gugatan, somasi, eksepsi, pledoi, dan strategi perkara"
        ),
        PraktisiInfo(
            id = "notaris",
            nama = "Notaris & PPAT",
            deskripsi = "Review akta, komparisi, legalitas tanah, dan jaminan"
        ),
        PraktisiInfo(
            id = "legal_corporate",
            nama = "Legal Corporate",
            deskripsi = "Kontrak bisnis, LDD, kepatuhan regulasi, dan RUPS"
        ),
        PraktisiInfo(
            id = "akademisi",
            nama = "Akademisi & Peneliti",
            deskripsi = "Kajian normatif, anotasi putusan, dan naskah akademik"
        )
    )

    val all: List<ReportType> = listOf(
        ReportType(
            id = "legal_opinion",
            nama = "Pendapat Hukum (Legal Opinion)",
            deskripsi = "Analisis hukum komprehensif beserta dasar pasal, risiko, dan rekomendasi praktis.",
            praktisiIds = listOf("advokat", "legal_corporate", "akademisi"),
            kategori = "Analisis",
            fields = listOf(
                ReportField("klien", "Nama Klien", "Misal: PT Nusantara Maju", required = true),
                ReportField("nomor_perkara", "Nomor Referensi / Perkara", "Opsional, misal: LO-2026/01"),
                ReportField("pokok_sengketa", "Pokok Permasalahan / Isu Hukum", "Jelaskan fakta utama dan pertanyaan hukum", required = true, multiline = true),
                ReportField("tujuan", "Tujuan Klien", "Misal: Mitigasi risiko sebelum gugatan", multiline = true)
            ),
            instruksiSistem = "Susun Legal Opinion profesional dengan struktur: I. Latar Belakang & Fakta Hukum, II. Isu Hukum, III. Dasar Hukum, IV. Analisis Hukum, V. Risiko & Rekomendasi Strategis."
        ),
        ReportType(
            id = "somasi_draft",
            nama = "Draf Somasi / Teguran Hukum",
            deskripsi = "Surat peringatan hukum tegas dengan batas waktu pemenuhan prestasi dan ancaman upaya hukum.",
            praktisiIds = listOf("advokat", "legal_corporate"),
            kategori = "Litigasi",
            fields = listOf(
                ReportField("klien", "Nama Klien (Pengirim)", "Misal: Bapak Andi Wijaya", required = true),
                ReportField("pihak_lawan", "Pihak Penerima Somasi", "Misal: PT Sejahtera Abadi", required = true),
                ReportField("nomor_perkara", "Nomor Surat / Perjanjian", "Opsional"),
                ReportField("pokok_sengketa", "Kronologi Wanprestasi / Pelanggaran", "Uraikan kewajiban yang dilanggar dan nominal kerugian", required = true, multiline = true),
                ReportField("tenggat", "Batas Waktu Tanggapan", "Misal: 7 hari kalender")
            ),
            instruksiSistem = "Susun surat Somasi resmi sesuai praktik advokat Indonesia berdasarkan Pasal 1238 KUHPerdata dengan bahasa tegas, sopan, terukur, memuat duduk perkara, tuntutan prestasi, dan batas waktu."
        ),
        ReportType(
            id = "case_strategy",
            nama = "Strategi Penanganan Perkara",
            deskripsi = "Peta langkah litigasi dan non-litigasi, kekuatan alat bukti, serta analisis peluang.",
            praktisiIds = listOf("advokat"),
            kategori = "Litigasi",
            fields = listOf(
                ReportField("klien", "Nama Klien", "Misal: Ibu Sari Lestari", required = true),
                ReportField("nomor_perkara", "Nomor Perkara", "Misal: 123/Pdt.G/2026/PN Jkt.Sel"),
                ReportField("pokok_sengketa", "Ringkasan Sengketa & Posisi Klien", "Penggugat / Tergugat / Pelapor / Terlapor", required = true, multiline = true),
                ReportField("alat_bukti", "Alat Bukti yang Dimiliki", "Surat, saksi, ahli, bukti elektronik", multiline = true)
            ),
            instruksiSistem = "Buat strategi penanganan perkara berurutan: analisis posisi hukum, kekuatan & kelemahan alat bukti (Pasal 1866 KUHPerdata / HIR), opsi mediasi/ADR, tahapan litigasi, serta estimasi mitigasi risiko."
        ),
        ReportType(
            id = "gugatan_outline",
            nama = "Kerangka Gugatan Perdata",
            deskripsi = "Posita dan petitum terstruktur untuk perkara wanprestasi atau perbuatan melawan hukum.",
            praktisiIds = listOf("advokat"),
            kategori = "Litigasi",
            fields = listOf(
                ReportField("klien", "Nama Penggugat", "Identitas singkat Penggugat", required = true),
                ReportField("pihak_lawan", "Nama Tergugat", "Identitas singkat Tergugat", required = true),
                ReportField("nomor_perkara", "Pengadilan Negeri Tujuan", "Misal: PN Jakarta Pusat"),
                ReportField("pokok_sengketa", "Duduk Perkara & Kerugian", "Jelaskan hubungan hukum, pelanggaran, dan nilai tuntutan", required = true, multiline = true)
            ),
            instruksiSistem = "Susun kerangka Gugatan Perdata lengkap sesuai HIR/RBg memuat: Kompetensi Pengadilan, Kedudukan Para Pihak, Posita (duduk perkara kronologis), dan Petitum Primair & Subsidair."
        ),
        ReportType(
            id = "legal_memorandum",
            nama = "Nota Analisis / Legal Memo",
            deskripsi = "Ringkasan eksekutif cepat untuk diskusi internal firma atau direksi perusahaan.",
            praktisiIds = listOf("advokat", "legal_corporate", "notaris", "akademisi"),
            kategori = "Analisis",
            fields = listOf(
                ReportField("klien", "Ditujukan Kepada / Klien", "Misal: Direksi / Partner", required = true),
                ReportField("nomor_perkara", "Subjek / Nomor Memo", "Misal: MEMO-2026/04"),
                ReportField("pokok_sengketa", "Pertanyaan Hukum & Fakta", "Uraikan inti persoalan yang hendak dikaji", required = true, multiline = true)
            ),
            instruksiSistem = "Susun Legal Memorandum ringkas, padat, dan tajam dengan format: Pertanyaan Hukum, Jawaban Singkat, Fakta Kunci, Analisis Hukum, dan Tindak Lanjut."
        ),
        ReportType(
            id = "contract_review",
            nama = "Tinjauan Risiko Kontrak",
            deskripsi = "Audit klausul kritis, celah hukum, force majeure, wanprestasi, dan usulan redaksi ulang.",
            praktisiIds = listOf("legal_corporate", "advokat", "notaris"),
            kategori = "Korporasi",
            fields = listOf(
                ReportField("klien", "Nama Klien / Pihak yang Diwakili", "Misal: PT Karya Teknologi", required = true),
                ReportField("nomor_perkara", "Jenis / Nomor Kontrak", "Misal: Perjanjian Kerja Sama Vendor"),
                ReportField("pokok_sengketa", "Ringkasan Klausul / Teks Kontrak", "Tempel klausul penting yang ingin ditinjau", required = true, multiline = true)
            ),
            instruksiSistem = "Lakukan tinjauan risiko kontrak menurut hukum perikatan Indonesia (Buku III KUHPerdata). Identifikasi klausul berisiko tinggi/sedang/rendah, risiko yuridis, dan usulan perbaikan redaksi."
        ),
        ReportType(
            id = "ldd_report",
            nama = "Uji Tuntas Hukum (LDD Ringkas)",
            deskripsi = "Pemeriksaan aspek badan hukum, perizinan, kontrak material, aset, dan perkara.",
            praktisiIds = listOf("legal_corporate", "notaris"),
            kategori = "Korporasi",
            fields = listOf(
                ReportField("klien", "Perusahaan Target / Klien", "Misal: PT Sinar Energi", required = true),
                ReportField("nomor_perkara", "Tujuan Transaksi", "Akuisisi / Investasi / Joint Venture"),
                ReportField("pokok_sengketa", "Cakupan & Temuan Awal", "Sebutkan bidang usaha, aset, dan isu yang diketahui", required = true, multiline = true)
            ),
            instruksiSistem = "Susun ringkasan laporan Legal Due Diligence (LDD) dengan cakupan: Struktur Korporasi & Anggaran Dasar, Perizinan (OSS/NIB), Ketenagakerjaan, Perpajakan/Aset, Potensi Sengketa, dan Daftar Tindak Lanjut (CP)."
        ),
        ReportType(
            id = "compliance_check",
            nama = "Analisis Kepatuhan Regulasi",
            deskripsi = "Evaluasi kewajiban kepatuhan usaha, perlindungan data pribadi (UU PDP), dan perizinan.",
            praktisiIds = listOf("legal_corporate", "akademisi"),
            kategori = "Korporasi",
            fields = listOf(
                ReportField("klien", "Nama Perusahaan / Organisasi", "Misal: PT Digital Solusi", required = true),
                ReportField("nomor_perkara", "Sektor Usaha / Regulasi", "Misal: Fintech, UU PDP, Ketenagakerjaan"),
                ReportField("pokok_sengketa", "Deskripsi Proses Bisnis / Isu", "Uraikan aktivitas yang akan dievaluasi", required = true, multiline = true)
            ),
            instruksiSistem = "Susun laporan kepatuhan regulasi dengan tabel/daftar kewajiban hukum, risiko sanksi administratif/pidana, tingkat kepatuhan, dan peta jalan remediasi."
        ),
        ReportType(
            id = "akta_checklist",
            nama = "Audit & Komparisi Akta Notaris",
            deskripsi = "Verifikasi syarat formil, materiil, kewenangan bertindak, dan kelengkapan dokumen akta.",
            praktisiIds = listOf("notaris"),
            kategori = "Kenotariatan",
            fields = listOf(
                ReportField("klien", "Nama Para Penghadap / Klien", "Misal: PT Graha Pratama & Tuan B", required = true),
                ReportField("nomor_perkara", "Jenis Akta", "Misal: Pendirian PT / Jual Beli / APHT"),
                ReportField("pokok_sengketa", "Detail Objek & Kondisi Penghadap", "Status perkawinan, persetujuan RUPS/pasangan, sertifikat", required = true, multiline = true)
            ),
            instruksiSistem = "Susun kajian kenotariatan berdasarkan UU Jabatan Notaris (UU 2/2014) mencakup: verifikasi kewenangan & komparisi, kelengkapan syarat formil/materiil, risiko kebatalan akta, serta rekomendasi klausul pengaman."
        ),
        ReportType(
            id = "land_due_diligence",
            nama = "Kajian Legalitas Tanah & Jaminan",
            deskripsi = "Analisis status sertifikat, Hak Tanggungan, potensi sengketa agraria, dan mitigasi PPAT.",
            praktisiIds = listOf("notaris", "advokat"),
            kategori = "Kenotariatan",
            fields = listOf(
                ReportField("klien", "Nama Klien / Pembeli / Kreditur", "Misal: Ibu Rina Hartati", required = true),
                ReportField("nomor_perkara", "Jenis & Nomor Hak", "Misal: SHM No. 1234"),
                ReportField("pokok_sengketa", "Fakta Lapangan & Riwayat Tanah", "Kondisi fisik, blokir, pajak PBB/BPHTB, riwayat peralihan", required = true, multiline = true)
            ),
            instruksiSistem = "Susun kajian hukum pertanahan berdasarkan UUPA, PP 24/1997, dan UU Hak Tanggungan. Bahas keabsahan alas hak, verifikasi wajib ke BPN, kewajiban pajak, serta mitigasi risiko sengketa."
        ),
        ReportType(
            id = "case_annotation",
            nama = "Anotasi Putusan Pengadilan",
            deskripsi = "Bedah rasio decidendi, konsistensi yurisprudensi, dan kritik akademik atas putusan.",
            praktisiIds = listOf("akademisi", "advokat"),
            kategori = "Akademik",
            fields = listOf(
                ReportField("klien", "Topik / Fokus Kajian", "Misal: Perlindungan Konsumen Digital", required = true),
                ReportField("nomor_perkara", "Nomor Putusan", "Misal: Putusan MA No. 123 K/Pdt/2025"),
                ReportField("pokok_sengketa", "Ringkasan Amar & Pertimbangan Hakim", "Uraikan duduk perkara dan pertimbangan pokok", required = true, multiline = true)
            ),
            instruksiSistem = "Buat anotasi putusan akademik yang mendalam meliputi: Ringkasan Fakta & Amar, Identifikasi Ratio Decidendi & Obiter Dictum, Kesesuaian dengan Norma & Yurisprudensi, serta Catatan Kritis."
        ),
        ReportType(
            id = "academic_brief",
            nama = "Ringkasan Naskah Akademik",
            deskripsi = "Landasan filosofis, sosiologis, dan yuridis untuk usulan kebijakan atau kajian peraturan.",
            praktisiIds = listOf("akademisi", "legal_corporate"),
            kategori = "Akademik",
            fields = listOf(
                ReportField("klien", "Judul / Instansi Tujuan", "Misal: Rancangan Kebijakan Keamanan Data", required = true),
                ReportField("nomor_perkara", "Bidang Regulasi", "Misal: Hukum Administrasi / Teknologi"),
                ReportField("pokok_sengketa", "Rumusan Masalah & Tujuan", "Jelaskan permasalahan publik dan target pengaturan", required = true, multiline = true)
            ),
            instruksiSistem = "Susun ringkasan Naskah Akademik sesuai UU Pembentukan Peraturan Perundang-undangan (UU 12/2011 jo UU 13/2022): Latar Belakang, Landasan Filosofis-Sosiologis-Yuridis, dan Arah Pengaturan."
        )
    )

    fun byId(id: String): ReportType? = all.find { it.id == id }

    fun byPraktisi(praktisiId: String): List<ReportType> =
        all.filter { it.praktisiIds.contains(praktisiId) }

    fun praktisiName(praktisiId: String): String =
        praktisiList.find { it.id == praktisiId }?.nama
            ?: praktisiId.replace("_", " ").replaceFirstChar { it.uppercase() }
}
