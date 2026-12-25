package com.example.data.catalog

/**
 * Deterministic, memory-efficient offline legal template engine providing
 * EXACTLY 10,000 unique Indonesian legal document templates:
 *   100 real Indonesian legal document archetypes (12 categories)
 *   x 10 industry / party sectors
 *   x 10 legal drafting tiers / postures
 *   = 10,000 unique templates (tpl_00001 .. tpl_10000).
 *
 * Only lightweight metadata descriptors live in memory; full structured draft
 * text is synthesized instantaneously on demand when opened, copied, exported,
 * or handed to Gemini AI for further customization.
 */
data class TemplateArchetype(
    val code: String,
    val title: String,
    val category: String,
    val dasarHukum: String,
    val summary: String,
    val openingHeader: String,
    val bodyClauses: List<String>
)

data class TemplateSector(
    val id: String,
    val label: String,
    val partyContext: String,
    val complianceNote: String
)

data class TemplatePosture(
    val id: String,
    val label: String,
    val draftingNote: String,
    val closingClause: String
)

object TemplateLibraryEngine {
    val categories: List<String> = listOf(
        "Perdata & Gugatan",
        "Surat Kuasa & Somasi",
        "Kontrak & Bisnis",
        "Korporasi & RUPS",
        "Notaris & Properti",
        "Ketenagakerjaan",
        "Keluarga & Waris",
        "Pidana & Kepolisian",
        "Perizinan & PDP",
        "TUN & Pajak",
        "Kepailitan & PKPU",
        "HKI & Digital"
    )

    val sectors: List<TemplateSector> = listOf(
        TemplateSector("umum", "Perorangan", "antar perseorangan / subjek hukum pribadi", "Sesuaikan identitas KTP dan domisili hukum para pihak."),
        TemplateSector("pt", "PT / Korporasi", "Perseroan Terbatas sesuai UU No. 40 Tahun 2007 jo. UU Cipta Kerja", "Lampirkan akta pendirian, perubahan terakhir, SK Kemenkumham, dan NPWP badan."),
        TemplateSector("umkm", "UMKM / CV", "badan usaha CV, Firma, atau UMKM", "Pastikan kewenangan sekutu komanditer/komplementer atau pemilik usaha terverifikasi."),
        TemplateSector("startup", "Startup & Tech", "perusahaan teknologi, SaaS, atau platform digital", "Perhatikan klausul SLA, lisensi kode sumber, kerahasiaan data, dan kepatuhan PSE."),
        TemplateSector("konstruksi", "Konstruksi", "proyek konstruksi, EPC, atau infrastruktur", "Rujuk UU No. 2 Tahun 2017 tentang Jasa Konstruksi, retensi, dan berita acara serah terima."),
        TemplateSector("properti", "Properti", "transaksi tanah, bangunan, apartemen, atau kawasan industri", "Verifikasi sertifikat SHM/SHGB, IMB/PBG, PBB terakhir, dan riwayat bebas sengketa."),
        TemplateSector("fintech", "Bank & Fintech", "lembaga keuangan, pembiayaan, atau fintech", "Perhatikan ketentuan POJK, BI, kerahasiaan bank, dan tata cara penagihan beretika."),
        TemplateSector("kesehatan", "Kesehatan", "rumah sakit, klinik, apotek, atau tenaga medis", "Selaraskan dengan UU No. 17 Tahun 2023 tentang Kesehatan dan kerahasiaan rekam medis."),
        TemplateSector("manufaktur", "Manufaktur", "rantai pasok, distribusi, perdagangan, atau pabrik", "Rinci spesifikasi barang, Incoterms bila lintas daerah/negara, dan garansi mutu."),
        TemplateSector("energi", "Energi & Tambang", "sektor energi, migas, EBT, atau pertambangan", "Selaraskan dengan perizinan berusaha berbasis risiko, K3, dan kewajiban lingkungan hidup.")
    )

    val postures: List<TemplatePosture> = listOf(
        TemplatePosture("standar", "Standar Lengkap", "Format lengkap siap pemberkasan resmi.", "Segala perubahan hanya sah apabila dituangkan secara tertulis dan ditandatangani Para Pihak."),
        TemplatePosture("ringkas", "Ringkas Eksekutif", "Versi padat langsung ke pokok hukum & tindakan.", "Dokumen ini disusun secara ringkas untuk pengambilan keputusan cepat tanpa mengurangi keabsahan hukum."),
        TemplatePosture("penggugat", "Posisi Kreditur", "Menekankan perlindungan hak, tagihan, dan pemulihan kerugian.", "Pihak Pertama berhak menempuh seluruh upaya hukum yang tersedia termasuk bunga, denda, dan biaya perkara."),
        TemplatePosture("tergugat", "Posisi Debitur", "Menekankan proporsionalitas, mitigasi risiko, dan batas tanggung jawab.", "Setiap klaim wajib dibuktikan secara sah dan tanggung jawab dibatasi secara proporsional sesuai nilai aktual."),
        TemplatePosture("vendor", "Pro-Vendor", "Melindungi penyedia barang/jasa dari keterlambatan bayar & scope creep.", "Perubahan lingkup pekerjaan di luar kesepakatan awal wajib diatur melalui Addendum dan penyesuaian biaya."),
        TemplatePosture("klien", "Pro-Klien", "Melindungi pengguna/pembeli terkait mutu, tenggat waktu, dan jaminan.", "Pihak Penyedia menjamin hasil pekerjaan bebas cacat dan memenuhi standar mutu yang disepakati."),
        TemplatePosture("damai", "Opsi Mediasi", "Bernada konstruktif untuk musyawarah & penyelesaian damai.", "Para Pihak sepakat mengedepankan musyawarah mufakat dan mediasi sebelum menempuh jalur litigasi."),
        TemplatePosture("tegas", "Eskalasi Tegas", "Bernada final dengan tenggat tegas sebelum langkah hukum.", "Apabila tidak diindahkan hingga batas waktu berakhir, langkah hukum perdata/pidana akan ditempuh tanpa pemberitahuan ulang."),
        TemplatePosture("audit", "Kepatuhan Audit", "Siap lampiran due diligence, audit internal, & regulator.", "Dokumen dilengkapi kontrol kepatuhan, penyimpanan arsip, dan mekanisme audit sesuai regulasi berlaku."),
        TemplatePosture("bilingual", "Ringkas ID-EN", "Menyertakan terminologi hukum Indonesia & padanan Inggris.", "In the event of any discrepancy between Bahasa Indonesia and English terms, the Bahasa Indonesia version shall prevail (Law No. 24/2009).")
    )

    val archetypes: List<TemplateArchetype> = listOf(
        // 1. Perdata & Gugatan (10)
        TemplateArchetype("GUG_WP", "Gugatan Wanprestasi", "Perdata & Gugatan", "Pasal 1238 & 1243 KUHPerdata", "Gugatan perdata atas ingkar janji kontrak.", "SURAT GUGATAN WANPRESTASI", listOf(
            "I. Identitas Penggugat [PIHAK_1] dan Tergugat [PIHAK_2] serta domisili hukum di [KOTA].",
            "II. Posita (Duduk Perkara): Uraian hubungan hukum, objek [NILAI_OBJEK], kewajiban prestasi, dan bukti somasi.",
            "III. Rincian Kerugian Materiil dan Imateriil yang dapat dibuktikan serta permohonan bunga moratoir.",
            "IV. Permohonan Sita Jaminan (Conservatoir Beslag) bila terdapat dugaan pengalihan aset.",
            "V. Petitum Primair & Subsidair (Ex Aequo et Bono)."
        )),
        TemplateArchetype("GUG_PMH", "Gugatan Perbuatan Melawan Hukum (PMH)", "Perdata & Gugatan", "Pasal 1365 KUHPerdata", "Gugatan atas tindakan melawan hukum yang menimbulkan kerugian.", "SURAT GUGATAN PERBUATAN MELAWAN HUKUM", listOf(
            "I. Kedudukan Hukum Penggugat [PIHAK_1] terhadap Tergugat [PIHAK_2].",
            "II. Fakta Perbuatan Melawan Hukum: pelanggaran kewajiban hukum, hak subjektif, atau kepatutan.",
            "III. Hubungan Kausalitas (sebab-akibat) antara perbuatan Tergugat dengan kerugian [NILAI_OBJEK].",
            "IV. Petitum ganti rugi, pemulihan keadaan semula, dan uang paksa (dwangsom)."
        )),
        TemplateArchetype("GUG_GS", "Gugatan Sederhana (Small Claim Court)", "Perdata & Gugatan", "Perma No. 4 Tahun 2019", "Gugatan sederhana untuk nilai sengketa perdata di bawah Rp500 juta.", "GUGATAN SEDERHANA", listOf(
            "I. Identitas Penggugat [PIHAK_1] & Tergugat [PIHAK_2] dalam satu wilayah hukum Pengadilan Negeri [KOTA].",
            "II. Alasan Gugatan: uraian singkat perjanjian/fakta, nilai tuntutan [NILAI_OBJEK], dan bukti surat awal.",
            "III. Tuntutan (Petitum) yang jelas tanpa permohonan sita jaminan atau eksepsi panjang."
        )),
        TemplateArchetype("JWB_EKS", "Jawaban & Eksepsi Tergugat", "Perdata & Gugatan", "Pasal 133, 134, 136 HIR", "Tangkisan formil (kompetensi/obscuur libel) dan jawaban pokok perkara.", "JAWABAN DAN EKSEPSI TERGUGAT", listOf(
            "I. Dalam Eksepsi: kompetensi absolut/relatif, gugatan kurang pihak (plurium litis consortium), dan obscuur libel.",
            "II. Dalam Pokok Perkara: bantahan terstruktur atas posita Penggugat [PIHAK_2] terkait [NILAI_OBJEK].",
            "III. Dalam Rekonvensi (opsional): dalil gugatan balik beserta bukti pendukung.",
            "IV. Petitum menolak gugatan atau menyatakan gugatan tidak dapat diterima (NO)."
        )),
        TemplateArchetype("REPLIK", "Replik Penggugat", "Perdata & Gugatan", "Praktik Hukum Acara Perdata", "Tanggapan Penggugat terhadap eksepsi dan jawaban Tergugat.", "REPLIK PENGGUGAT", listOf(
            "I. Pengantar dan penegasan tetap pada dalil gugatan perkara No. [NOMOR_SURAT].",
            "II. Tanggapan atas Eksepsi Tergugat [PIHAK_2].",
            "III. Tanggapan atas Jawaban Pokok Perkara disertai penegasan bukti hukum.",
            "IV. Permohonan agar Majelis Hakim mengabulkan seluruh gugatan Penggugat."
        )),
        TemplateArchetype("DUPLIK", "Duplik Tergugat", "Perdata & Gugatan", "Praktik Hukum Acara Perdata", "Tanggapan terakhir Tergugat sebelum tahap pembuktian.", "DUPLIK TERGUGAT", listOf(
            "I. Penolakan dalil replik Penggugat [PIHAK_1] kecuali yang diakui tegas.",
            "II. Penguatan eksepsi formil dan substansi pembelaan Tergugat [PIHAK_2].",
            "III. Penegasan kembali petitum dalam eksepsi maupun pokok perkara."
        )),
        TemplateArchetype("KSMP_PDT", "Kesimpulan Akhir Perdata", "Perdata & Gugatan", "HIR / RBg", "Rangkuman fakta persidangan, alat bukti surat, dan keterangan saksi.", "KESIMPULAN PERKARA PERDATA", listOf(
            "I. Ringkasan posisi perkara No. [NOMOR_SURAT] antara [PIHAK_1] dan [PIHAK_2].",
            "II. Analisis Alat Bukti Surat (P-1 s.d. akhir / T-1 s.d. akhir) dan nilai pembuktiannya.",
            "III. Sintesis Keterangan Saksi dan Ahli yang mendukung konstruksi hukum.",
            "IV. Penutup & permohonan putusan yang adil."
        )),
        TemplateArchetype("MEM_BAND", "Memori Banding Perdata", "Perdata & Gugatan", "UU No. 20 Tahun 1947", "Keberatan hukum atas putusan Pengadilan Negeri ke Pengadilan Tinggi.", "MEMORI BANDING", listOf(
            "I. Identitas Pembanding [PIHAK_1] dan Terbanding [PIHAK_2] serta tenggat pengajuan banding.",
            "II. Keberatan atas pertimbangan hukum Judex Factie Tingkat Pertama.",
            "III. Fakta dan bukti yang terlewat atau salah dinilai dalam perkara [NOMOR_SURAT].",
            "IV. Petitum membatalkan putusan Pengadilan Negeri dan mengadili sendiri."
        )),
        TemplateArchetype("MEM_KAS", "Memori Kasasi Mahkamah Agung", "Perdata & Gugatan", "Pasal 30 UU Mahkamah Agung", "Alasan kasasi atas salah penerapan hukum atau lalai syarat formil.", "MEMORI KASASI", listOf(
            "I. Pemenuhan syarat formil dan tenggat waktu 14 hari kalender sejak pernyataan kasasi.",
            "II. Alasan Kasasi: tidak berwenang, salah menerapkan hukum, atau melanggar syarat undang-undang.",
            "III. Uraian kaidah hukum dan yurisprudensi MA yang bertentangan dengan putusan sebelumnya.",
            "IV. Petitum mengabulkan kasasi dan membatalkan putusan Judex Factie."
        )),
        TemplateArchetype("PK_PDT", "Memori Peninjauan Kembali (PK)", "Perdata & Gugatan", "Pasal 67 UU Mahkamah Agung", "Upaya hukum luar biasa berbasis novum atau kekhilafan hakim.", "MEMORI PENINJAUAN KEMBALI", listOf(
            "I. Dasar permohonan PK dan bukti sumpah penemuan bukti baru (novum) perkara [NOMOR_SURAT].",
            "II. Uraian kekhilafan hakim atau kekeliruan nyata pada putusan berkekuatan hukum tetap.",
            "III. Korelasi novum dengan amar putusan yang dimohonkan pembatalan."
        )),

        // 2. Surat Kuasa & Somasi (9)
        TemplateArchetype("SOM_1", "Surat Somasi Pertama", "Surat Kuasa & Somasi", "Pasal 1238 KUHPerdata", "Teguran hukum resmi pertama kepada pihak yang lalai.", "SURAT SOMASI PERTAMA (TEGURAN HUKUM)", listOf(
            "I. Bertindak atas nama Klien [PIHAK_1] berdasarkan Surat Kuasa Khusus tertanggal [TANGGAL].",
            "II. Fakta kewajiban [PIHAK_2] senilai/berupa [NILAI_OBJEK] yang telah jatuh tempo.",
            "III. Peringatan tegas agar kewajiban diselesaikan paling lambat 7 (tujuh) hari kalender.",
            "IV. Pernyataan langkah hukum apabila somasi tidak diindahkan."
        )),
        TemplateArchetype("SOM_2", "Surat Somasi Kedua / Terakhir", "Surat Kuasa & Somasi", "Pasal 1238 & 1243 KUHPerdata", "Peringatan terakhir sebelum pendaftaran gugatan atau laporan resmi.", "SOMASI KEDUA DAN TERAKHIR", listOf(
            "I. Merujuk Somasi Pertama No. [NOMOR_SURAT] yang belum mendapat tanggapan memadai.",
            "II. Penegasan kembali tunggakan/kewajiban [PIHAK_2] atas [NILAI_OBJEK].",
            "III. Batas waktu akhir 3 x 24 jam sebelum ditempuh gugatan/upaya hukum penuh."
        )),
        TemplateArchetype("JWB_SOM", "Surat Tanggapan Somasi", "Surat Kuasa & Somasi", "Pasal 1244 KUHPerdata", "Jawaban resmi menolak atau mengklarifikasi tuduhan somasi.", "TANGGAPAN ATAS SURAT SOMASI", listOf(
            "I. Menanggapi surat teguran No. [NOMOR_SURAT] tertanggal [TANGGAL].",
            "II. Klarifikasi kronologi fakta dan dasar hukum pembelaan [PIHAK_1].",
            "III. Bantahan atas tuntutan [NILAI_OBJEK] atau penawaran jadwal penyelesaian damai."
        )),
        TemplateArchetype("SKU_LIT", "Surat Kuasa Khusus Litigasi", "Surat Kuasa & Somasi", "SEMA No. 6 Tahun 1994", "Kuasa khusus beracara di pengadilan negeri/agama/TUN.", "SURAT KUASA KHUSUS", listOf(
            "I. Pemberi Kuasa [PIHAK_1] memberikan kuasa kepada Penerima Kuasa (Advokat) dengan hak substitusi.",
            "II. Khusus untuk mewakili dalam perkara [NOMOR_SURAT] melawan [PIHAK_2] di Pengadilan [KOTA].",
            "III. Wewenang mengajukan gugatan, jawaban, pembuktian, perdamaian, dan upaya hukum."
        )),
        TemplateArchetype("SKU_SUB", "Surat Kuasa Substitusi", "Surat Kuasa & Somasi", "Pasal 1803 KUHPerdata", "Pelimpahan sebagian wewenang kuasa kepada rekan advokat.", "SURAT KUASA SUBSTITUSI", listOf(
            "I. Merujuk Surat Kuasa Khusus asli tertanggal [TANGGAL] dari [PIHAK_1].",
            "II. Melimpahkan kuasa kepada Advokat pengganti untuk menghadiri sidang/agenda [NOMOR_SURAT].",
            "III. Berlaku terbatas untuk keperluan yang disebut tegas dalam surat ini."
        )),
        TemplateArchetype("SKU_NON", "Surat Kuasa Non-Litigasi / Negosiasi", "Surat Kuasa & Somasi", "Pasal 1792 KUHPerdata", "Kuasa mewakili negosiasi, mediasi, atau pengurusan administrasi.", "SURAT KUASA UMUM / NON-LITIGASI", listOf(
            "I. Pemberi Kuasa [PIHAK_1] menguasakan pengurusan negosiasi/dokumen terkait [NILAI_OBJEK].",
            "II. Wewenang bertemu [PIHAK_2], menandatangani berita acara, dan menerima korespondensi resmi.",
            "III. Kewajiban pelaporan hasil pelaksanaan kuasa kepada Pemberi Kuasa."
        )),
        TemplateArchetype("SRT_PER", "Surat Peringatan (SP) Kontraktual", "Surat Kuasa & Somasi", "Pasal 1338 KUHPerdata", "Peringatan pelanggaran jadwal, mutu, atau klausul kerja sama.", "SURAT PERINGATAN KONTRAKTUAL", listOf(
            "I. Pemberitahuan ketidaksesuaian pelaksanaan perjanjian [NOMOR_SURAT] oleh [PIHAK_2].",
            "II. Daftar temuan spesifik beserta rujukan pasal kontrak yang dilanggar.",
            "III. Rencana tindakan perbaikan (corrective action plan) dan batas waktu penyelesaian."
        )),
        TemplateArchetype("INV_DEM", "Surat Penagihan Resmi (Demand Letter)", "Surat Kuasa & Somasi", "Pasal 1238 KUHPerdata", "Penagihan piutang komersial disertai lampiran invoice.", "SURAT PENAGIHAN PIUTANG (DEMAND LETTER)", listOf(
            "I. Rincian faktur/invoice jatuh tempo terkait [NILAI_OBJEK] atas nama [PIHAK_2].",
            "II. Instruksi pembayaran rekening resmi [PIHAK_1] beserta konfirmasi bukti transfer.",
            "III. Informasi eskalasi bila tidak diselesaikan dalam 14 hari kalender."
        )),
        TemplateArchetype("BA_MED", "Berita Acara Negosiasi & Mediasi", "Surat Kuasa & Somasi", "Perma No. 1 Tahun 2016", "Dokumentasi jalannya pertemuan penyelesaian sengketa.", "BERITA ACARA MEDIASI", listOf(
            "I. Waktu, tempat [KOTA], dan daftar hadir perwakilan [PIHAK_1] serta [PIHAK_2].",
            "II. Pokok permasalahan [NILAI_OBJEK] dan opsi penyelesaian yang diajukan.",
            "III. Kesepakatan sementara, jadwal tindak lanjut, dan tanda tangan para pihak."
        )),

        // 3. Kontrak & Bisnis (12)
        TemplateArchetype("KTR_MOU", "Nota Kesepahaman (MoU)", "Kontrak & Bisnis", "Pasal 1320 & 1338 KUHPerdata", "Kerangka kerja sama awal sebelum kontrak definitif.", "NOTA KESEPAHAMAN (MoU)", listOf(
            "Pasal 1: Maksud & Tujuan penjajakan kerja sama antara [PIHAK_1] dan [PIHAK_2].",
            "Pasal 2: Ruang Lingkup kegiatan, pertukaran data, dan kajian kelayakan.",
            "Pasal 3: Jangka Waktu, sifat mengikat terbatas, dan kerahasiaan.",
            "Pasal 4: Hukum yang berlaku dan penyelesaian musyawarah."
        )),
        TemplateArchetype("KTR_NDA", "Perjanjian Kerahasiaan (NDA)", "Kontrak & Bisnis", "UU Rahasia Dagang No. 30/2000", "Perlindungan informasi rahasia bisnis, klien, dan teknologi.", "PERJANJIAN KERAHASIAAN (NDA)", listOf(
            "Pasal 1: Definisi Informasi Rahasia dan pengecualian informasi publik.",
            "Pasal 2: Kewajiban penyimpanan aman, pembatasan akses, dan larangan pengungkapan.",
            "Pasal 3: Pengembalian atau pemusnahan data setelah kerja sama berakhir.",
            "Pasal 4: Jangka waktu kerahasiaan, ganti rugi, dan domisili hukum [KOTA]."
        )),
        TemplateArchetype("KTR_PKS", "Perjanjian Kerja Sama (PKS) Komersial", "Kontrak & Bisnis", "Pasal 1320 & 1338 KUHPerdata", "Kontrak kemitraan usaha lengkap hak, kewajiban, dan bagi hasil.", "PERJANJIAN KERJA SAMA (PKS)", listOf(
            "Pasal 1: Komparisi Para Pihak ([PIHAK_1] & [PIHAK_2]) dan premis bisnis.",
            "Pasal 2: Ruang lingkup, KPI, dan jadwal pelaksanaan.",
            "Pasal 3: Nilai transaksi [NILAI_OBJEK], skema pembayaran, dan pajak.",
            "Pasal 4: Force majeure, wanprestasi, pengakhiran, dan penyelesaian sengketa."
        )),
        TemplateArchetype("KTR_JBL", "Perjanjian Jual Beli Barang", "Kontrak & Bisnis", "Pasal 1457 KUHPerdata", "Kontrak pengadaan dan jual beli komoditas/barang komersial.", "PERJANJIAN JUAL BELI", listOf(
            "Pasal 1: Objek jual beli, spesifikasi mutu, kuantitas, dan harga [NILAI_OBJEK].",
            "Pasal 2: Pengiriman, pemeriksaan mutu (QC), dan peralihan risiko.",
            "Pasal 3: Tata cara pembayaran, garansi, dan klaim retur barang cacat."
        )),
        TemplateArchetype("KTR_JSA", "Perjanjian Jasa Konsultasi / Vendor", "Kontrak & Bisnis", "Pasal 1601 KUHPerdata", "Kontrak jasa profesional dengan milestone dan serah terima.", "PERJANJIAN PENYEDIAAN JASA", listOf(
            "Pasal 1: Ruang lingkup layanan (SOW), deliverable, dan SLA.",
            "Pasal 2: Imbal jasa [NILAI_OBJEK], termin penagihan, dan pemotongan pajak.",
            "Pasal 3: Hak kekayaan intelektual atas hasil kerja dan kerahasiaan.",
            "Pasal 4: Batasan tanggung jawab dan pemutusan kontrak."
        )),
        TemplateArchetype("KTR_DIS", "Perjanjian Distribusi & Keagenan", "Kontrak & Bisnis", "KUHPerdata & Hukum Dagang", "Penunjukan distributor/agen resmi wilayah pemasaran tertentu.", "PERJANJIAN DISTRIBUSI", listOf(
            "Pasal 1: Wilayah eksklusif/non-eksklusif dan target pembelian minimum.",
            "Pasal 2: Harga grosir, diskon, dan perlindungan merek dagang.",
            "Pasal 3: Pelaporan penjualan, garansi purnajual, dan pengakhiran."
        )),
        TemplateArchetype("KTR_JV", "Perjanjian Usaha Patungan (Joint Venture)", "Kontrak & Bisnis", "UU PT No. 40/2007", "Struktur kolaborasi pendirian entitas bisnis bersama.", "PERJANJIAN USAHA PATUNGAN (JV)", listOf(
            "Pasal 1: Komposisi saham, setoran modal [NILAI_OBJEK], dan struktur pengurus.",
            "Pasal 2: Reserved matters, pembagian dividen, dan deadlock resolution.",
            "Pasal 3: Ketentuan pengalihan saham (ROFR, tag-along, drag-along)."
        )),
        TemplateArchetype("KTR_FRN", "Perjanjian Waralaba (Franchise)", "Kontrak & Bisnis", "PP No. 35 Tahun 2024", "Lisensi sistem bisnis, merek, dan SOP bagi terwaralaba.", "PERJANJIAN WARALABA", listOf(
            "Pasal 1: Hak penggunaan merek/SOP dan lokasi operasional.",
            "Pasal 2: Franchise fee, royalty fee, dan dukungan pelatihan/promosi.",
            "Pasal 3: Pengawasan standar mutu dan kewajiban pasca berakhirnya kontrak."
        )),
        TemplateArchetype("KTR_PINJ", "Perjanjian Utang Piutang / Pinjaman", "Kontrak & Bisnis", "Pasal 1754 KUHPerdata", "Kontrak fasilitas pinjaman uang dengan jadwal angsuran.", "PERJANJIAN UTANG PIUTANG", listOf(
            "Pasal 1: Pokok pinjaman [NILAI_OBJEK], tujuan penggunaan, dan pencairan.",
            "Pasal 2: Suku bunga/bagi hasil, jadwal angsuran, dan denda keterlambatan.",
            "Pasal 3: Jaminan, keadaan wanprestasi (event of default), dan percepatan pelunasan."
        )),
        TemplateArchetype("KTR_ADD", "Addendum / Amandemen Kontrak", "Kontrak & Bisnis", "Pasal 1338 KUHPerdata", "Perubahan pasal, nilai, atau jangka waktu perjanjian induk.", "ADDENDUM PERJANJIAN", listOf(
            "I. Rujukan pada Perjanjian Induk No. [NOMOR_SURAT] antara [PIHAK_1] dan [PIHAK_2].",
            "II. Rincian pasal yang diubah, ditambah, atau dihapus (termasuk [NILAI_OBJEK]).",
            "III. Ketentuan lain yang tidak diubah dinyatakan tetap berlaku penuh."
        )),
        TemplateArchetype("KTR_TER", "Surat Pengakhiran Kontrak (Termination)", "Kontrak & Bisnis", "Pasal 1266 & 1267 KUHPerdata", "Pemberitahuan resmi pengakhiran kerja sama dan serah terima.", "SURAT PENGAKHIRAN PERJANJIAN", listOf(
            "I. Dasar pengakhiran merujuk pasal pemutusan pada perjanjian [NOMOR_SURAT].",
            "II. Tanggal efektif pengakhiran serta kewajiban rekonsiliasi pembayaran.",
            "III. Kewajiban pasca-kontrak (kerahasiaan, pengembalian aset, dan pelepasan hak)."
        )),
        TemplateArchetype("KTR_DAD", "Perjanjian Perdamaian (Dading)", "Kontrak & Bisnis", "Pasal 1851 KUHPerdata", "Kesepakatan damai mengakhiri sengketa secara final dan mengikat.", "PERJANJIAN PERDAMAIAN (DADING)", listOf(
            "Pasal 1: Pengakuan fakta sengketa dan komitmen penyelesaian damai.",
            "Pasal 2: Nilai dan jadwal pembayaran penyelesaian [NILAI_OBJEK].",
            "Pasal 3: Pelepasan klaim timbal balik (full and final settlement) setelah dipenuhi."
        )),

        // 4. Korporasi & RUPS (8)
        TemplateArchetype("COR_RUPS", "Berita Acara RUPS Tahunan / LB", "Korporasi & RUPS", "UU No. 40/2007 (UU PT)", "Risalah resmi rapat umum pemegang saham perseroan.", "BERITA ACARA RUPS", listOf(
            "I. Hari, tanggal [TANGGAL], tempat [KOTA], pemenuhan pemanggilan, dan daftar hadir kuorum.",
            "II. Mata acara rapat dan pembahasan perubahan pengurus/modal/dividen.",
            "III. Hasil keputusan dan pemberian kuasa pernyataan keputusan ke Notaris & AHU."
        )),
        TemplateArchetype("COR_SIRK", "Keputusan Sirkuler Pemegang Saham", "Korporasi & RUPS", "Pasal 91 UU PT", "Pengambilan keputusan pemegang saham di luar rapat resmi.", "KEPUTUSAN SIRKULER PEMEGANG SAHAM", listOf(
            "I. Persetujuan tertulis seluruh pemegang saham [PIHAK_1] atas agenda korporasi.",
            "II. Rincian keputusan strategis senilai [NILAI_OBJEK] atau perubahan AD.",
            "III. Kuasa kepada Direksi untuk menindaklanjuti pelaporan Kemenkumham."
        )),
        TemplateArchetype("COR_SKDIR", "Surat Keputusan (SK) Direksi", "Korporasi & RUPS", "Pasal 92 & 98 UU PT", "Penetapan kebijakan internal, penunjukan, atau otorisasi direksi.", "SURAT KEPUTUSAN DIREKSI", listOf(
            "I. Konsideran Menimbang & Mengingat Anggaran Dasar Perseroan.",
            "II. Diktum Keputusan: Menetapkan kebijakan/penunjukan [NILAI_OBJEK] di [KOTA].",
            "III. Tanggal mulai berlaku dan penandatanganan oleh Direktur berwenang."
        )),
        TemplateArchetype("COR_SHA", "Perjanjian Pemegang Saham (SHA)", "Korporasi & RUPS", "UU PT & KUHPerdata", "Aturan tata kelola, hak suara, dan perlindungan pemegang saham.", "PERJANJIAN PEMEGANG SAHAM (SHA)", listOf(
            "Pasal 1: Struktur kepemilikan, komposisi Direksi/Komisaris, dan kuorum.",
            "Pasal 2: Anti-dilution, hak memesan efek terlebih dahulu, dan pembatasan transfer.",
            "Pasal 3: Mekanisme exit, valuasi, dan penyelesaian kebuntuan."
        )),
        TemplateArchetype("COR_LDD", "Checklist & Laporan Legal Due Diligence", "Korporasi & RUPS", "Praktik Korporasi Indonesia", "Kerangka audit kepatuhan hukum perusahaan sebelum M&A/investasi.", "LAPORAN LEGAL DUE DILIGENCE (LDD)", listOf(
            "I. Ruang lingkup pemeriksaan: pendirian, saham, izin usaha, kontrak, aset, dan litigasi.",
            "II. Ringkasan temuan risiko (Tinggi / Sedang / Rendah).",
            "III. Rekomendasi perbaikan prasyarat transaksi (conditions precedent)."
        )),
        TemplateArchetype("COR_LO", "Pendapat Hukum (Legal Opinion)", "Korporasi & RUPS", "Praktik Advokat Indonesia", "Analisis hukum formal berbasis isu, pasal, dan risiko.", "PENDAPAT HUKUM (LEGAL OPINION)", listOf(
            "I. Pembatasan & Asumsi Pemeriksaan Dokumen.",
            "II. Posisi Kasus & Daftar Isu Hukum Utama.",
            "III. Dasar Hukum, Analisis Komprehensif, serta Rekomendasi Langkah."
        )),
        TemplateArchetype("COR_COM", "Surat Pernyataan Benturan Kepentingan", "Korporasi & RUPS", "Prinsip GCG & UU PT", "Deklarasi kepatuhan direksi/komisaris terkait conflict of interest.", "DEKLARASI BENTURAN KEPENTINGAN", listOf(
            "I. Identitas pengurus dan pernyataan keterbukaan hubungan afiliasi.",
            "II. Komitmen tidak menyalahgunakan jabatan untuk kepentingan pribadi.",
            "III. Sanksi internal sesuai kode etik perusahaan."
        )),
        TemplateArchetype("COR_SPA", "Perjanjian Jual Beli Saham (CSPA)", "Korporasi & RUPS", "Pasal 56 UU PT", "Transaksi pengalihan saham perseroan beserta persyaratan penutup.", "PERJANJIAN JUAL BELI SAHAM", listOf(
            "Pasal 1: Jumlah saham, harga [NILAI_OBJEK], dan penyesuaian nilai.",
            "Pasal 2: Conditions Precedent (persetujuan RUPS, pengumuman koran, dll.).",
            "Pasal 3: Pernyataan & Jaminan Penjual serta ganti rugi (indemnity)."
        )),

        // 5. Notaris & Properti (8)
        TemplateArchetype("NOT_SEW", "Perjanjian Sewa Menyewa Properti", "Notaris & Properti", "Pasal 1548 KUHPerdata", "Sewa rumah, ruko, gedung, atau lahan dengan deposit.", "PERJANJIAN SEWA MENYEWA", listOf(
            "Pasal 1: Objek sewa, alamat [KOTA], luas, dan alas hak sertifikat.",
            "Pasal 2: Jangka waktu, harga sewa [NILAI_OBJEK], dan uang jaminan.",
            "Pasal 3: Pemeliharaan, pajak, larangan subsewa, dan serah terima kembali."
        )),
        TemplateArchetype("NOT_PPJB", "Perjanjian Pengikatan Jual Beli (PPJB)", "Notaris & Properti", "PP No. 12/2021 & KUHPerdata", "Pengikatan awal jual beli tanah/bangunan sebelum AJB PPAT.", "PPJB TANAH & BANGUNAN", listOf(
            "Pasal 1: Identitas objek sertifikat, IMB/PBG, dan harga [NILAI_OBJEK].",
            "Pasal 2: Termin pembayaran, denda keterlambatan, dan syarat AJB.",
            "Pasal 3: Jaminan bebas sita/sengketa dan penguasaan fisik objek."
        )),
        TemplateArchetype("NOT_KUT", "Surat Pernyataan Penguasaan Fisik Tanah", "Notaris & Properti", "PP No. 24 Tahun 1997", "Pernyataan riwayat penguasaan lahan beriktikad baik.", "SURAT PERNYATAAN PENGUASAAN FISIK", listOf(
            "I. Identitas pemohon [PIHAK_1] serta batas-batas utara/timur/selatan/barat tanah.",
            "II. Pernyataan penguasaan terus-menerus tanpa sengketa dengan pihak lain.",
            "III. Tanda tangan saksi batas dan mengetahui aparat kelurahan/desa."
        )),
        TemplateArchetype("NOT_FID", "Draf Jaminan Fidusia", "Notaris & Properti", "UU No. 42 Tahun 1999", "Pengikatan jaminan benda bergerak atau peralatan.", "PERJANJIAN JAMINAN FIDUSIA", listOf(
            "Pasal 1: Identitas pemberi & penerima fidusia serta perjanjian pokok.",
            "Pasal 2: Daftar objek jaminan dan nilai penjaminan [NILAI_OBJEK].",
            "Pasal 3: Kewajiban pendaftaran di Kemenkumham dan tata cara eksekusi sesuai Putusan MK 18/2019."
        )),
        TemplateArchetype("NOT_HT", "Checklist Pemasangan Hak Tanggungan", "Notaris & Properti", "UU No. 4 Tahun 1996", "Panduan dokumen SKMHT/APHT untuk jaminan tanah.", "CHECKLIST & KERANGKA APHT", listOf(
            "I. Verifikasi sertifikat asli, NJOP/PBB, perjanjian kredit, dan persetujuan pasangan/RUPS.",
            "II. Klausul peringkat hak tanggungan dan nilai tanggungan [NILAI_OBJEK].",
            "III. Pendaftaran ke Kantor Pertanahan (BPN) untuk penerbitan SHT."
        )),
        TemplateArchetype("NOT_HIB", "Surat Pernyataan / Akta Hibah", "Notaris & Properti", "Pasal 1666 KUHPerdata", "Pemberian cuma-cuma atas harta bergerak atau tanah.", "SURAT PERNYATAAN HIBAH", listOf(
            "I. Identitas Pemberi Hibah [PIHAK_1] dan Penerima Hibah [PIHAK_2].",
            "II. Rincian objek hibah senilai [NILAI_OBJEK] serta persetujuan ahli waris bila relevan.",
            "III. Penegasan syarat pajak dan peralihan hak sesuai ketentuan."
        )),
        TemplateArchetype("NOT_KWS", "Perjanjian Kerja Sama Pengelolaan Lahan", "Notaris & Properti", "KUHPerdata & UUPA", "Pemanfaatan bersama tanah komersial/perkebunan/properti.", "PKS PENGELOLAAN LAHAN", listOf(
            "Pasal 1: Status alas hak tanah dan ruang lingkup pengembangan.",
            "Pasal 2: Skema bagi hasil, biaya operasional, dan perizinan bangunan.",
            "Pasal 3: Jangka waktu dan pengembalian kondisi lahan."
        )),
        TemplateArchetype("NOT_CGR", "Checklist Pendirian Yayasan / Perkumpulan", "Notaris & Properti", "UU Yayasan No. 16/2001", "Persyaratan dokumen pendirian badan hukum nirlaba.", "CHECKLIST PENDIRIAN YAYASAN", listOf(
            "I. Nama yayasan, maksud sosial/keagamaan/kemanusiaan, dan kekayaan awal.",
            "II. Struktur Pembina, Pengurus, dan Pengawas beserta KTP/NPWP.",
            "III. Proses pengesahan akta notaris di sistem AHU Online."
        )),

        // 6. Ketenagakerjaan (8)
        TemplateArchetype("HR_PKWT", "Perjanjian Kerja Waktu Tertentu (PKWT)", "Ketenagakerjaan", "PP No. 35 Tahun 2021", "Kontrak kerja proyek/musiman/jangka waktu tertentu.", "PERJANJIAN KERJA WAKTU TERTENTU (PKWT)", listOf(
            "Pasal 1: Jabatan, lokasi kerja [KOTA], dan masa kontrak.",
            "Pasal 2: Upah [NILAI_OBJEK], tunjangan, jam kerja, dan BPJS.",
            "Pasal 3: Uang kompensasi akhir PKWT, kerahasiaan, dan pemutusan."
        )),
        TemplateArchetype("HR_PKWTT", "Perjanjian Kerja Tetap (PKWTT)", "Ketenagakerjaan", "UU Ketenagakerjaan jo. UU CK", "Kontrak karyawan tetap dengan masa percobaan maksimal 3 bulan.", "PERJANJIAN KERJA WAKTU TIDAK TERTENTU", listOf(
            "Pasal 1: Penempatan, deskripsi tugas, dan masa percobaan.",
            "Pasal 2: Remunerasi [NILAI_OBJEK], cuti, dan fasilitas kesehatan.",
            "Pasal 3: Disiplin kerja, tata tertib, dan kepatuhan peraturan perusahaan."
        )),
        TemplateArchetype("HR_NDA", "Perjanjian Kerahasiaan & Non-Kompetisi", "Ketenagakerjaan", "UU Rahasia Dagang", "Perlindungan rahasia perusahaan oleh karyawan/direksi.", "PERJANJIAN KERAHASIAAN KARYAWAN", listOf(
            "Pasal 1: Akses data rahasia, pelanggan, dan algoritma.",
            "Pasal 2: Larangan menyebarkan dokumen selama dan setelah bekerja.",
            "Pasal 3: Pengembalian perangkat kerja dan konsekuensi pelanggaran."
        )),
        TemplateArchetype("HR_SP", "Surat Peringatan Karyawan (SP I/II/III)", "Ketenagakerjaan", "UU No. 13/2003 jo. UU CK", "Teguran disiplin tertulis bertingkat sesuai Peraturan Perusahaan.", "SURAT PERINGATAN KARYAWAN", listOf(
            "I. Identitas karyawan [PIHAK_2], jabatan, dan nomor surat [NOMOR_SURAT].",
            "II. Uraian pelanggaran tata tertib dan pasal PP/PKB yang dilanggar.",
            "III. Masa berlaku 6 bulan dan konsekuensi jika mengulangi pelanggaran."
        )),
        TemplateArchetype("HR_PHK", "Surat Pemberitahuan PHK & Hak Pesangon", "Ketenagakerjaan", "PP No. 35 Tahun 2021", "Pemberitahuan resmi pemutusan hubungan kerja minimal 14 hari kerja.", "SURAT PEMBERITAHUAN PHK", listOf(
            "I. Alasan hukum PHK dan tanggal efektif berakhirnya hubungan kerja.",
            "II. Rincian perhitungan uang pesangon, UPMK, dan UPH [NILAI_OBJEK].",
            "III. Hak karyawan mengajukan tanggapan/perundingan bipartit dalam 7 hari kerja."
        )),
        TemplateArchetype("HR_BIP", "Risalah Perundingan Bipartit", "Ketenagakerjaan", "UU PPHI No. 2 Tahun 2004", "Dokumentasi musyawarah perselisihan hubungan industrial.", "RISALAH PERUNDINGAN BIPARTIT", listOf(
            "I. Waktu, tempat [KOTA], dan daftar hadir pengusaha serta pekerja/serikat.",
            "II. Pokok perselisihan hak/kepentingan/PHK dan usulan masing-masing pihak.",
            "III. Kesimpulan: tercapai kesepakatan atau gagal (siap lanjut tripartit Disnaker)."
        )),
        TemplateArchetype("HR_PKB", "Kerangka Peraturan Perusahaan (PP)", "Ketenagakerjaan", "Pasal 108-115 UU 13/2003", "Draft pokok peraturan internal untuk disahkan Disnaker.", "PERATURAN PERUSAHAAN", listOf(
            "Bab I: Ruang lingkup, penerimaan karyawan, dan golongan jabatan.",
            "Bab II: Waktu kerja, lembur, pengupahan, tunjangan, dan cuti.",
            "Bab III: Tata tertib, sanksi disiplin, keluh kesah, dan pengesahan Disnaker."
        )),
        TemplateArchetype("HR_FRL", "Perjanjian Kerja Lepas (Freelance)", "Ketenagakerjaan", "Pasal 1601 KUHPerdata", "Kontrak kerja berbasis output tanpa hubungan kerja tetap.", "PERJANJIAN PEKERJA LEPAS", listOf(
            "Pasal 1: Scope of work, tenggat hasil kerja, dan revisi.",
            "Pasal 2: Honorarium [NILAI_OBJEK], pemotongan PPh 21, dan pembayaran.",
            "Pasal 3: Kepemilikan hak cipta deliverable dan kerahasiaan."
        )),

        // 7. Keluarga & Waris (7)
        TemplateArchetype("KEL_PNK", "Perjanjian Perkawinan (Pisah Harta)", "Keluarga & Waris", "Putusan MK 69/PUU-XIII/2015", "Pengaturan pemisahan harta dan utang sebelum/selama menikah.", "PERJANJIAN PERKAWINAN", listOf(
            "Pasal 1: Pemisahan harta bawaan, penghasilan, dan kewajiban masing-masing pihak.",
            "Pasal 2: Pengelolaan aset bersama rumah tangga secara sukarela.",
            "Pasal 3: Pencatatan resmi di KUA/Dukcapil agar berlaku terhadap pihak ketiga."
        )),
        TemplateArchetype("KEL_CER", "Gugatan Cerai / Permohonan Talak", "Keluarga & Waris", "UU Perkawinan & KHI", "Sistematika gugatan perceraian di Pengadilan Agama/Negeri.", "GUGATAN PERCERAIAN", listOf(
            "I. Identitas Penggugat [PIHAK_1], Tergugat [PIHAK_2], dan data akta nikah.",
            "II. Posita: kronologi perselisihan terus-menerus dan upaya perdamaian keluarga.",
            "III. Petitum cerai, hak asuh anak, nafkah, dan pembagian harta bersama bila dimohonkan."
        )),
        TemplateArchetype("KEL_WRS", "Surat Pernyataan Ahli Waris", "Keluarga & Waris", "KUHPerdata / KHI", "Dokumen penegasan susunan ahli waris sah pewaris.", "SURAT PERNYATAAN AHLI WARIS", listOf(
            "I. Data pewaris, nomor akta kematian, dan tempat tinggal terakhir di [KOTA].",
            "II. Daftar lengkap seluruh ahli waris sah beserta hubungan kekerabatan.",
            "III. Pernyataan kebenaran dan pengesahan saksi serta pejabat berwenang."
        )),
        TemplateArchetype("KEL_BWR", "Kesepakatan Pembagian Harta Waris", "Keluarga & Waris", "KUHPerdata / KHI", "Pembagian damai atas aset peninggalan pewaris.", "PERJANJIAN PEMBAGIAN HARTA WARIS", listOf(
            "I. Inventarisasi aset waris (tanah, rekening, kendaraan) senilai [NILAI_OBJEK].",
            "II. Porsi pembagian yang disepakati seluruh ahli waris tanpa paksaan.",
            "III. Penyelesaian kewajiban pajak/utang pewaris sebelum balik nama."
        )),
        TemplateArchetype("KEL_WAS", "Draf Surat Wasiat (Testament)", "Keluarga & Waris", "Pasal 875 KUHPerdata", "Pernyataan kehendak terakhir mengenai peruntukan harta.", "SURAT WASIAT", listOf(
            "I. Pernyataan kehendak bebas pembuat wasiat [PIHAK_1] dalam keadaan cakap hukum.",
            "II. Peruntukan aset [NILAI_OBJEK] dengan memperhatikan bagian mutlak (legitieme portie).",
            "III. Penunjukan pelaksana wasiat dan saran pembuatan di hadapan Notaris."
        )),
        TemplateArchetype("KEL_ASH", "Kesepakatan Hak Asuh & Nafkah Anak", "Keluarga & Waris", "UU Perlindungan Anak", "Pengaturan pengasuhan, jadwal kunjungan, dan biaya pendidikan.", "KESEPAKATAN PENGASUHAN ANAK", listOf(
            "I. Prinsip kepentingan terbaik bagi anak sebagai dasar utama.",
            "II. Jadwal pengasuhan, liburan, dan akses komunikasi terbuka.",
            "III. Kontribusi biaya bulanan, kesehatan, dan pendidikan [NILAI_OBJEK]."
        )),
        TemplateArchetype("KEL_PER", "Permohonan Perwalian / Penetapan Pengadilan", "Keluarga & Waris", "UU Perkawinan & HIR", "Permohonan penetapan wali bagi anak di bawah umur.", "PERMOHONAN PENETAPAN PERWALIAN", listOf(
            "I. Identitas Pemohon dan alasan perlunya penunjukan wali hukum.",
            "II. Daftar harta anak yang perlu dilindungi untuk kepentingan pendidikan/hukum.",
            "III. Petitum penetapan Pemohon sebagai wali yang sah."
        )),

        // 8. Pidana & Kepolisian (8)
        TemplateArchetype("PID_LP", "Laporan Polisi / Pengaduan Masyarakat", "Pidana & Kepolisian", "Pasal 108 KUHAP & UU 1/2023", "Draft uraian kronologi laporan dugaan tindak pidana.", "SURAT PENGADUAN / LAPORAN PIDANA", listOf(
            "I. Identitas Pelapor [PIHAK_1] dan Terlapor [PIHAK_2] (bila diketahui).",
            "II. Uraian peristiwa pidana (locus, tempus delicti, modus operandi, dan kerugian [NILAI_OBJEK]).",
            "III. Daftar bukti permulaan dan saksi-saksi awal yang diajukan."
        )),
        TemplateArchetype("PID_PR", "Permohonan Praperadilan", "Pidana & Kepolisian", "Pasal 77 KUHAP & Put. MK 21/2014", "Pengujian sah tidaknya penangkapan, penahanan, atau tersangka.", "PERMOHONAN PRAPERADILAN", listOf(
            "I. Identitas Pemohon [PIHAK_1] melawan Termohon (Penyidik/Penuntut Umum).",
            "II. Alasan permohonan: tidak terpenuhinya dua alat bukti sah atau prosedur formil.",
            "III. Petitum menyatakan penetapan tersangka/tindakan tidak sah."
        )),
        TemplateArchetype("PID_EKP", "Nota Keberatan (Eksepsi) Pidana", "Pidana & Kepolisian", "Pasal 156 KUHAP", "Eksepsi atas surat dakwaan batal demi hukum atau tidak jelas.", "NOTA KEBERATAN (EKSEPSI) TERDAKWA", listOf(
            "I. Pendahuluan dan penghormatan terhadap proses peradilan di Pengadilan Negeri [KOTA].",
            "II. Keberatan kompetensi atau kecacatan formil/materiil surat dakwaan.",
            "III. Petitum menerima eksepsi dan membebaskan Terdakwa."
        )),
        TemplateArchetype("PID_PLD", "Nota Pembelaan (Pledoi)", "Pidana & Kepolisian", "Pasal 182 KUHAP", "Pembelaan hukum terdakwa menanggapi tuntutan JPU.", "NOTA PEMBELAAN (PLEDOI)", listOf(
            "I. Analisis fakta persidangan dan keterangan saksi yang meringankan.",
            "II. Pengujian unsur-unsur pasal dakwaan secara objektif.",
            "III. Keadaan meringankan dan permohonan putusan bebas/lepas/seadil-adilnya."
        )),
        TemplateArchetype("PID_RJ", "Surat Kesepakatan Restorative Justice", "Pidana & Kepolisian", "Perpol 8/2021 & Perja 15/2020", "Perdamaian perkara pidana tertentu untuk pemulihan kerugian.", "KESEPAKATAN PERDAMAIAN (RESTORATIVE JUSTICE)", listOf(
            "I. Pernyataan penyesalan dan kesepakatan memulihkan kerugian [NILAI_OBJEK].",
            "II. Pernyataan korban [PIHAK_1] mencabut laporan/tidak menuntut lebih lanjut.",
            "III. Permohonan penghentian penyidikan/penuntutan secara resmi."
        )),
        TemplateArchetype("PID_TGH", "Permohonan Penangguhan Penahanan", "Pidana & Kepolisian", "Pasal 31 KUHAP", "Permohonan pengalihan/penangguhan tahanan dengan penjamin.", "PERMOHONAN PENANGGUHAN PENAHANAN", listOf(
            "I. Identitas Tersangka/Terdakwa dan penjamin keluarga/kuasa hukum.",
            "II. Jaminan tidak melarikan diri, tidak menghilangkan bukti, dan kooperatif.",
            "III. Lampiran KTP penjamin dan surat keterangan medis/pekerjaan bila ada."
        )),
        TemplateArchetype("PID_BAP", "Surat Permintaan Salinan BAP / SP2HP", "Pidana & Kepolisian", "Pasal 72 KUHAP & Perkap", "Permintaan resmi perkembangan penanganan perkara ke penyidik.", "PERMOHONAN SP2HP / SALINAN DOKUMEN", listOf(
            "I. Rujukan nomor Laporan Polisi [NOMOR_SURAT] atas nama [PIHAK_1].",
            "II. Permintaan informasi resmi perkembangan penyidikan dan salinan yang diperkenankan hukum.",
            "III. Alamat korespondensi dan kontak kuasa hukum."
        )),
        TemplateArchetype("PID_PBL", "Surat Pernyataan Pencabutan Laporan", "Pidana & Kepolisian", "KUHAP", "Pencabutan pengaduan pidana khususnya delik aduan.", "SURAT PENCABUTAN LAPORAN", listOf(
            "I. Identitas Pelapor [PIHAK_1] merujuk nomor laporan [NOMOR_SURAT].",
            "II. Penjelasan penyelesaian damai dan pencabutan tanpa paksaan pihak manapun.",
            "III. Permohonan agar proses hukum dihentikan sesuai ketentuan berlaku."
        )),

        // 9. Perizinan & PDP (8)
        TemplateArchetype("PDP_PRV", "Kebijakan Privasi (Privacy Policy) UU PDP", "Perizinan & PDP", "UU No. 27 Tahun 2022 (UU PDP)", "Kebijakan pemrosesan data pribadi untuk aplikasi & web.", "KEBIJAKAN PRIVASI (UU PDP)", listOf(
            "Pasal 1: Jenis data pribadi yang dikumpulkan dan dasar pemrosesan yang sah.",
            "Pasal 2: Tujuan pemrosesan, retensi data, dan perlindungan keamanan siber.",
            "Pasal 3: Hak subjek data (akses, koreksi, hapus) dan kontak DPO/PPDP."
        )),
        TemplateArchetype("PDP_DPA", "Perjanjian Pemrosesan Data (DPA)", "Perizinan & PDP", "UU No. 27 Tahun 2022 (UU PDP)", "Kontrak antara Pengendali Data dan Prosesor Data.", "DATA PROCESSING AGREEMENT (DPA)", listOf(
            "Pasal 1: Peran Pengendali ([PIHAK_1]) vs Prosesor ([PIHAK_2]) dan ruang lingkup data.",
            "Pasal 2: Kewajiban keamanan teknis/organisasi dan pelaporan insiden 3x24 jam.",
            "Pasal 3: Sub-prosesor, transfer lintas batas, dan penghapusan data pasca kontrak."
        )),
        TemplateArchetype("PDP_CSN", "Formulir Persetujuan Subjek Data (Consent)", "Perizinan & PDP", "Pasal 20-22 UU PDP", "Pernyataan izin eksplisit pengumpulan dan pemrosesan data.", "FORMULIR PERSETUJUAN DATA PRIBADI", listOf(
            "I. Informasi jelas tentang data yang dikumpulkan dan tujuan penggunaan.",
            "II. Pilihan centang persetujuan sukarela & informasi penarikan persetujuan.",
            "III. Identitas pengendali data dan kanal pengaduan."
        )),
        TemplateArchetype("PDP_INC", "Notifikasi Kegagalan Perlindungan Data", "Perizinan & PDP", "Pasal 46 UU PDP", "Surat pemberitahuan insiden kebocoran data dalam 3x24 jam.", "PEMBERITAHUAN INSIDEN DATA (UU PDP)", listOf(
            "I. Data pribadi yang terungkap dan perkiraan jumlah subjek terdampak.",
            "II. Waktu kejadian, kronologi teknis singkat, dan dampak yang mungkin timbul.",
            "III. Langkah mitigasi, pemulihan sistem, dan rekomendasi keamanan pengguna."
        )),
        TemplateArchetype("IZN_OSS", "Checklist Perizinan Berusaha OSS-RBA", "Perizinan & PDP", "PP No. 5 Tahun 2021", "Daftar persyaratan KBLI, NIB, dan Sertifikat Standar.", "CHECKLIST PERIZINAN OSS-RBA", listOf(
            "I. Verifikasi KBLI 2020, skala risiko usaha, dan kesesuaian tata ruang (KKPR).",
            "II. Dokumen lingkungan (SPPL/UKL-UPL/AMDAL) serta PBG/SLF bila diperlukan.",
            "III. Pelaporan LKPM berkala untuk menjaga kepatuhan izin."
        )),
        TemplateArchetype("IZN_SOP", "Kebijakan Anti-Suap & Gratifikasi (ISO 37001)", "Perizinan & PDP", "UU Tipikor & ISO 37001", "Panduan kepatuhan anti-korupsi bagi karyawan & mitra.", "KEBIJAKAN ANTI-PENYUAPAN", listOf(
            "I. Larangan mutlak pemberian/penerimaan suap, uang pelicin, dan gratifikasi ilegal.",
            "II. Batas penerimaan hadiah bisnis dan prosedur pelaporan wajib.",
            "III. Mekanisme whistleblowing yang melindungi pelapor."
        )),
        TemplateArchetype("IZN_KYC", "Formulir Uji Tuntas Pelanggan (KYC / AML)", "Perizinan & PDP", "UU TPPU & POJK", "Deklarasi pemilik manfaat akhir (Beneficial Owner).", "FORMULIR KYC & BENEFICIAL OWNER", listOf(
            "I. Identitas badan usaha/perorangan, NPWP, dan sumber dana transaksi [NILAI_OBJEK].",
            "II. Pernyataan Beneficial Owner dan status PEP (Politically Exposed Person).",
            "III. Tanda tangan dan komitmen pembaruan data."
        )),
        TemplateArchetype("IZN_K3", "Surat Komitmen Kepatuhan K3 & Lingkungan", "Perizinan & PDP", "UU No. 1/1970 & UU PPLH", "Pernyataan standar keselamatan kerja dan pengelolaan limbah.", "SURAT KOMITMEN K3 & LINGKUNGAN", listOf(
            "I. Kewajiban APD, pelatihan K3, dan prosedur tanggap darurat.",
            "II. Larangan pencemaran dan standar pengolahan limbah B3/non-B3.",
            "III. Hak inspeksi dan sanksi penghentian pekerjaan bila melanggar."
        )),

        // 10. TUN & Pajak (7)
        TemplateArchetype("TUN_KBR", "Surat Keberatan Administrasi (Upaya Adm.)", "TUN & Pajak", "UU No. 30/2014 & Perma 6/2018", "Langkah wajib upaya administratif sebelum gugatan PTUN.", "SURAT KEBERATAN ADMINISTRATIF", listOf(
            "I. Identitas Pemohon [PIHAK_1] dan rujukan KTUN [NOMOR_SURAT].",
            "II. Uraian pelanggaran asas umum pemerintahan yang baik (AUPB) / wewenang.",
            "III. Permohonan pencabutan atau perbaikan keputusan pejabat TUN."
        )),
        TemplateArchetype("TUN_GUG", "Gugatan Tata Usaha Negara (PTUN)", "TUN & Pajak", "UU No. 5/1986 jo. UU 51/2009", "Sistematika gugatan pembatalan SK pejabat pemerintah.", "SURAT GUGATAN TUN", listOf(
            "I. Pemenuhan tenggat 90 hari, legal standing, dan upaya administratif.",
            "II. Objek sengketa (konkret, individual, final) berupa keputusan [NOMOR_SURAT].",
            "III. Alasan gugatan bertentangan dengan UU & AUPB serta petitum pembatalan."
        )),
        TemplateArchetype("PJK_KBR", "Surat Keberatan Pajak (DJP)", "TUN & Pajak", "Pasal 25 UU KUP", "Pengajuan keberatan terhadap SKPKB/SKPN/pemotongan pajak.", "SURAT KEBERATAN PAJAK", listOf(
            "I. Identitas Wajib Pajak [PIHAK_1], NPWP, dan nomor ketetapan [NOMOR_SURAT].",
            "II. Jumlah pajak terutang menurut hitungan Wajib Pajak vs fiskus ([NILAI_OBJEK]).",
            "III. Alasan yuridis beserta lampiran pembukuan/faktur pendukung."
        )),
        TemplateArchetype("PJK_BND", "Surat Banding Pengadilan Pajak", "TUN & Pajak", "UU Pengadilan Pajak No. 14/2002", "Banding terhadap keputusan keberatan pajak dalam 3 bulan.", "SURAT BANDING PAJAK", listOf(
            "I. Pemenuhan persyaratan formil (1 surat untuk 1 keputusan, jangka waktu 3 bulan).",
            "II. Rekonsiliasi koreksi pajak dan dasar peraturan perpajakan.",
            "III. Petitum mengabulkan banding dan membatalkan koreksi terutang."
        )),
        TemplateArchetype("TUN_KIP", "Permohonan Informasi Publik (PPID)", "TUN & Pajak", "UU KIP No. 14 Tahun 2008", "Surat permintaan resmi keterbukaan dokumen publik.", "PERMOHONAN INFORMASI PUBLIK", listOf(
            "I. Identitas Pemohon [PIHAK_1] dan tujuan penggunaan informasi.",
            "II. Rincian dokumen/data publik yang diminta.",
            "III. Tenggat tanggapan 10 hari kerja + perpanjangan 7 hari kerja."
        )),
        TemplateArchetype("TUN_OMB", "Laporan Pengaduan ke Ombudsman RI", "TUN & Pajak", "UU No. 37 Tahun 2008", "Pengaduan dugaan maladministrasi pelayanan publik.", "LAPORAN PENGADUAN MALADMINISTRASI", listOf(
            "I. Instansi terlapor dan kronologi dugaan penundaan berlarut/penyimpangan prosedur.",
            "II. Bukti telah menyampaikan laporan langsung ke instansi terkait.",
            "III. Harapan tindakan korektif pelayanan publik."
        )),
        TemplateArchetype("PJK_PWR", "Surat Permintaan Penundaan / Angsuran Pajak", "TUN & Pajak", "Pasal 9 ayat (4) UU KUP", "Permohonan keringanan jadwal pembayaran pajak.", "PERMOHONAN ANGSURAN PAJAK", listOf(
            "I. Nilai ketetapan pajak [NILAI_OBJEK] dan kendala likuiditas arus kas.",
            "II. Usulan jadwal angsuran dan bukti laporan keuangan terbaru.",
            "III. Pernyataan kesanggupan melunasi tepat waktu."
        )),

        // 11. Kepailitan & PKPU (7)
        TemplateArchetype("PKP_PRM", "Permohonan PKPU Kreditur", "Kepailitan & PKPU", "Pasal 222 UU No. 37/2004", "Permohonan penundaan kewajiban pembayaran utang di Pengadilan Niaga.", "PERMOHONAN PKPU", listOf(
            "I. Pembuktian adanya minimal 2 (dua) kreditur dan utang jatuh tempo [NILAI_OBJEK].",
            "II. Pembuktian sederhana berdasarkan kontrak, invoice, dan somasi.",
            "III. Permohonan pengangkatan Hakim Pengawas & Pengurus."
        )),
        TemplateArchetype("PKP_PAI", "Permohonan Pernyataan Pailit", "Kepailitan & PKPU", "Pasal 2 ayat (1) UU 37/2004", "Permohonan pailit terhadap debitur yang berhenti membayar.", "PERMOHONAN PAILIT", listOf(
            "I. Legal standing Pemohon [PIHAK_1] dan identitas Termohon [PIHAK_2].",
            "II. Fakta terpenuhinya syarat dua kreditur & utang dapat ditagih [NILAI_OBJEK].",
            "III. Usulan Kurator dan petitum pernyataan pailit."
        )),
        TemplateArchetype("PKP_TAG", "Surat Pengajuan Tagihan Kreditur", "Kepailitan & PKPU", "Pasal 115 & 270 UU 37/2004", "Pendaftaran piutang kepada Kurator/Pengurus PKPU.", "SURAT PENGAJUAN TAGIHAN", listOf(
            "I. Klasifikasi kreditur (separatis / preferen / konkuren) dan nilai total [NILAI_OBJEK].",
            "II. Rincian pokok, bunga, denda, dan perhitungan hingga tanggal putusan.",
            "III. Lampiran bukti kontrak, rekening koran, dan dokumen jaminan."
        )),
        TemplateArchetype("PKP_PRK", "Rencana Perdamaian PKPU (Proposal)", "Kepailitan & PKPU", "Pasal 265 UU 37/2004", "Usulan restrukturisasi pembayaran utang kepada seluruh kreditur.", "PROPOSAL PERDAMAIAN PKPU", listOf(
            "I. Proyeksi arus kas, pemulihan bisnis, dan sumber pendanaan.",
            "II. Skema pembayaran per kelas kreditur (grace period, tenor, haircut bila ada).",
            "III. Mekanisme pengawasan pasca homologasi."
        )),
        TemplateArchetype("PKP_BTM", "Surat Keberatan Daftar Piutang Sementara", "Kepailitan & PKPU", "UU No. 37/2004", "Bantahan pencocokan piutang dalam rapat verifikasi.", "KEBERATAN DAFTAR PIUTANG", listOf(
            "I. Rujukan selisih angka pada daftar piutang sementara [NOMOR_SURAT].",
            "II. Bukti pendukung pembayaran sebagian atau klausul bunga.",
            "III. Permintaan revisi dalam Daftar Piutang Tetap."
        )),
        TemplateArchetype("PKP_SRA", "Surat Kuasa Rapat Kreditur Niaga", "Kepailitan & PKPU", "UU No. 37/2004", "Kuasa khusus menghadiri rapat kreditur & pemungutan suara.", "SURAT KUASA RAPAT KREDITUR", listOf(
            "I. Wewenang menghadiri rapat pencocokan piutang dan pemungutan suara proposal.",
            "II. Batas instruksi persetujuan atau penolakan rencana perdamaian.",
            "III. Lampiran identitas direktur dan akta kewenangan."
        )),
        TemplateArchetype("PKP_LPR", "Ringkasan Analisis Risiko Insolvensi", "Kepailitan & PKPU", "UU No. 37/2004 & UU PT", "Memorandum mitigasi aset dan hak kreditur menghadapi gagal bayar.", "ANALISIS RISIKO INSOLVENSI", listOf(
            "I. Posisi aset jaminan, risiko clawback (actio pauliana), dan kewajiban pajak.",
            "II. Strategi opsi restrukturisasi damai vs eksekusi Pengadilan Niaga.",
            "III. Timeline tindakan cepat bagi manajemen [PIHAK_1]."
        )),

        // 12. HKI & Digital (8)
        TemplateArchetype("HKI_MRK", "Surat Kuasa & Permohonan Merek", "HKI & Digital", "UU No. 20/2016 (MIG)", "Pengajuan pendaftaran merek dagang/jasa ke DJKI.", "PENDAFTARAN MEREK DAGANG", listOf(
            "I. Nama merek, etiket visual, dan penentuan kelas barang/jasa Nice Classification.",
            "II. Surat pernyataan kepemilikan sah dan kuasa konsultan KI bila dipakai.",
            "III. Daftar cek penelusuran awal guna menghindari persamaan pada pokoknya."
        )),
        TemplateArchetype("HKI_CPT", "Perjanjian Pengalihan Hak Cipta", "HKI & Digital", "UU No. 28/2014 (Hak Cipta)", "Pengalihan hak ekonomi karya desain, software, musik, atau konten.", "PERJANJIAN PENGALIHAN HAK CIPTA", listOf(
            "Pasal 1: Identifikasi ciptaan dan cakupan hak ekonomi yang dialihkan.",
            "Pasal 2: Imbalan/royalti [NILAI_OBJEK] serta jaminan orisinalitas karya.",
            "Pasal 3: Perlindungan hak moral pencipta."
        )),
        TemplateArchetype("HKI_LIS", "Perjanjian Lisensi Merek / Software", "HKI & Digital", "UU MIG & UU Hak Cipta", "Pemberian izin penggunaan aset KI secara eksklusif/non-eksklusif.", "PERJANJIAN LISENSI", listOf(
            "Pasal 1: Objek lisensi, wilayah, jangka waktu, dan larangan sublisensi.",
            "Pasal 2: Skema biaya lisensi/royalti [NILAI_OBJEK] dan hak audit.",
            "Pasal 3: Pencatatan perjanjian lisensi pada DJKI agar mengikat pihak ketiga."
        )),
        TemplateArchetype("HKI_TAK", "Surat Takedown Pelanggaran HKI / Konten", "HKI & Digital", "UU ITE & UU Hak Cipta", "Permintaan penghapusan konten bajakan atau pelanggaran merek.", "SURAT PEMBERITAHUAN TAKEDOWN", listOf(
            "I. Bukti kepemilikan hak atas merek/ciptaan milik [PIHAK_1].",
            "II. Daftar URL/tautan konten yang melanggar hak kekayaan intelektual.",
            "III. Permintaan penghapusan cepat dalam 3x24 jam untuk menghindari proses hukum."
        )),
        TemplateArchetype("DIG_TOS", "Syarat & Ketentuan Aplikasi / SaaS (ToS)", "HKI & Digital", "UU ITE & UU Perlindungan Konsumen", "Aturan penggunaan platform digital, langganan, dan batasan tanggung jawab.", "SYARAT & KETENTUAN LAYANAN (ToS)", listOf(
            "Pasal 1: Pendaftaran akun, kewajiban keamanan sandi, dan larangan penyalahgunaan.",
            "Pasal 2: Paket langganan [NILAI_OBJEK], kebijakan refund, dan pembaruan fitur.",
            "Pasal 3: Batasan tanggung jawab, hak KI platform, dan penyelesaian sengketa."
        )),
        TemplateArchetype("DIG_SLA", "Perjanjian Tingkat Layanan (SLA)", "HKI & Digital", "Praktik Kontrak IT", "Standar uptime, waktu respons tiket, dan kredit layanan.", "SERVICE LEVEL AGREEMENT (SLA)", listOf(
            "Pasal 1: Target ketersediaan sistem (misal 99,5% per bulan) dan jendela pemeliharaan.",
            "Pasal 2: Prioritas insiden (P1-P4) beserta SLA respons dan resolusi.",
            "Pasal 3: Kompensasi kredit layanan bila target SLA tidak tercapai."
        )),
        TemplateArchetype("DIG_INF", "Perjanjian Endorsement / Influencer", "HKI & Digital", "KUHPerdata & UU ITE", "Kontrak promosi digital lengkap hak penggunaan konten dan eksklusivitas.", "PERJANJIAN ENDORSEMENT", listOf(
            "Pasal 1: Jumlah konten, platform, jadwal tayang, dan panduan merek.",
            "Pasal 2: Honorarium [NILAI_OBJEK], hak tayang iklan berbayar, dan eksklusivitas kategori.",
            "Pasal 3: Kewajiban etika, larangan konten melanggar hukum, dan takedown."
        )),
        TemplateArchetype("DIG_ITE", "Somasi Pencemaran Nama Baik / Hoaks Digital", "HKI & Digital", "UU ITE No. 1/2024", "Teguran resmi penghapusan unggahan menyesatkan dan klarifikasi.", "SOMASI & HAK JAWAB DIGITAL", listOf(
            "I. Bukti tangkapan layar unggahan, akun penyebar, dan waktu publikasi.",
            "II. Klarifikasi fakta objektif dan dampak reputasi terhadap [PIHAK_1].",
            "III. Permintaan penghapusan konten dan permintaan maaf tertulis dalam 3x24 jam."
        ))
    )

    // Total count verification: 100 archetypes x 10 sectors x 10 postures = 10,000 templates
    val totalCount: Int = archetypes.size * sectors.size * postures.size

    fun buildId(index: Int): String = "tpl_${(index + 1).toString().padStart(5, '0')}"

    fun parseIndex(id: String): Int? {
        val legacyIndex = legacyIdMap[id]
        if (legacyIndex != null) return legacyIndex
        if (!id.startsWith("tpl_")) return null
        val num = id.removePrefix("tpl_").toIntOrNull() ?: return null
        val idx = num - 1
        return if (idx in 0 until totalCount) idx else null
    }

    private val legacyIdMap: Map<String, Int> = mapOf(
        "tpl_somasi" to findArchetypeIndex("SOM_1"),
        "tpl_kuasa" to findArchetypeIndex("SKU_LIT"),
        "tpl_nda" to findArchetypeIndex("KTR_NDA"),
        "tpl_mou" to findArchetypeIndex("KTR_MOU"),
        "tpl_pks" to findArchetypeIndex("KTR_PKS"),
        "tpl_sewa" to findArchetypeIndex("NOT_SEW"),
        "tpl_gugatan" to findArchetypeIndex("GUG_WP"),
        "tpl_rups" to findArchetypeIndex("COR_RUPS"),
        "tpl_lo" to findArchetypeIndex("COR_LO"),
        "tpl_tunda_eksekusi" to findArchetypeIndex("PKP_LPR")
    )

    private fun findArchetypeIndex(code: String): Int {
        val archIdx = archetypes.indexOfFirst { it.code == code }.coerceAtLeast(0)
        return archIdx * (sectors.size * postures.size)
    }

    fun decompose(index: Int): Triple<TemplateArchetype, TemplateSector, TemplatePosture> {
        val perArchetype = sectors.size * postures.size
        val archIdx = (index / perArchetype).coerceIn(0, archetypes.lastIndex)
        val rem = index % perArchetype
        val sectorIdx = (rem / postures.size).coerceIn(0, sectors.lastIndex)
        val postureIdx = (rem % postures.size).coerceIn(0, postures.lastIndex)
        return Triple(archetypes[archIdx], sectors[sectorIdx], postures[postureIdx])
    }

    fun renderContent(
        index: Int,
        values: Map<String, String> = emptyMap(),
        firmName: String = "Legal Assistant • by.wahyu"
    ): String {
        val (arch, sector, posture) = decompose(index)
        val p1 = values["pihak_1"]?.takeIf { it.isNotBlank() } ?: "[Nama Pihak Pertama / Klien]"
        val p2 = values["pihak_2"]?.takeIf { it.isNotBlank() } ?: "[Nama Pihak Kedua / Lawan]"
        val nomor = values["nomor_surat"]?.takeIf { it.isNotBlank() } ?: "[Nomor Surat / Perkara]"
        val kota = values["kota"]?.takeIf { it.isNotBlank() } ?: "[Kota / Pengadilan]"
        val tanggal = values["tanggal"]?.takeIf { it.isNotBlank() } ?: "[Tanggal Dokumen]"
        val nilai = values["nilai_objek"]?.takeIf { it.isNotBlank() } ?: "[Nilai / Objek Perkara]"
        val catatan = values["catatan"]?.trim().orEmpty()

        fun replaceVars(text: String): String = text
            .replace("[PIHAK_1]", p1)
            .replace("[PIHAK_2]", p2)
            .replace("[NOMOR_SURAT]", nomor)
            .replace("[KOTA]", kota)
            .replace("[TANGGAL]", tanggal)
            .replace("[NILAI_OBJEK]", nilai)

        val sb = StringBuilder()
        sb.appendLine(arch.openingHeader)
        sb.appendLine("Kode Template : ${buildId(index)} | ${arch.category}")
        sb.appendLine("Sektor / Pihak: ${sector.label} | Varian: ${posture.label}")
        sb.appendLine("Nomor         : $nomor")
        sb.appendLine("Tempat/Tgl    : $kota, $tanggal")
        sb.appendLine("Dasar Hukum   : ${arch.dasarHukum}")
        sb.appendLine()
        sb.appendLine("PARA PIHAK / IDENTITAS:")
        sb.appendLine("1. $p1 (Selanjutnya disebut Pihak Pertama / Klien)")
        sb.appendLine("2. $p2 (Selanjutnya disebut Pihak Kedua / Lawan)")
        sb.appendLine("Konteks       : ${sector.partyContext}.")
        sb.appendLine("Pendekatan    : ${posture.draftingNote}")
        sb.appendLine()
        sb.appendLine("STRUKTUR & KLAUSUL POKOK:")
        arch.bodyClauses.forEach { clause ->
            sb.appendLine(replaceVars(clause))
            sb.appendLine()
        }
        if (catatan.isNotBlank()) {
            sb.appendLine("FAKTA / CATATAN TAMBAHAN KHUSUS:")
            sb.appendLine(catatan)
            sb.appendLine()
        }
        sb.appendLine("KLAUSUL PENUTUP & KEPATUHAN:")
        sb.appendLine("- ${sector.complianceNote}")
        sb.appendLine("- ${posture.closingClause}")
        sb.appendLine()
        sb.appendLine("Demikian naskah ini disusun sebagai draf kerja legal drafting. Wajib diperiksa dan disesuaikan oleh praktisi hukum berlisensi.")
        sb.appendLine()
        sb.appendLine("$kota, $tanggal")
        sb.appendLine("Pihak Pertama / Kuasa Hukum,             Pihak Kedua / Penerima,")
        sb.appendLine()
        sb.appendLine("( $p1 )                      ( $p2 )")
        sb.appendLine()
        sb.appendLine("Disiapkan dengan $firmName")
        return sb.toString().trim()
    }
}
