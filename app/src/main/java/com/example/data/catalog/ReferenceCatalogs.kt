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
    val isiTemplate: String
)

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
    val entries = listOf(
        LegalTemplateEntry(
            id = "tpl_somasi",
            judul = "Surat Somasi Pertama (Wanprestasi)",
            kategori = "Litigasi",
            deskripsi = "Template teguran resmi kepada debitur atau mitra bisnis yang lalai memenuhi kewajiban.",
            isiTemplate = """
                Nomor   : [Nomor Surat]
                Perihal : SOMASI PERTAMA (TEGURAN HUKUM)

                Kepada Yth.
                [Nama Penerima / Perusahaan]
                [Alamat Lengkap]

                Dengan hormat,
                Kami yang bertanda tangan di bawah ini bertindak untuk dan atas nama Klien kami, [Nama Klien], berdasarkan Surat Kuasa Khusus tertanggal [Tanggal].

                Bahwa berdasarkan [Judul & Tanggal Perjanjian], Saudara memiliki kewajiban untuk [Uraian Kewajiban/Pembayaran Sebesar Rp ...] yang telah jatuh tempo pada [Tanggal Jatuh Tempo].

                Hingga surat ini diterbitkan, Saudara belum melaksanakan kewajiban tersebut sehingga patut diduga telah melakukan Wanprestasi sebagaimana dimaksud Pasal 1238 jo. Pasal 1243 KUHPerdata.

                Oleh karena itu, kami memberi waktu paling lambat 7 (tujuh) hari kalender sejak surat ini diterima untuk menyelesaikan kewajiban tersebut. Apabila diabaikan, Klien kami akan menempuh upaya hukum baik perdata maupun pidana yang tersedia.

                Hormat kami,
                [Nama Advokat / Firma]
            """.trimIndent()
        ),
        LegalTemplateEntry(
            id = "tpl_kuasa",
            judul = "Surat Kuasa Khusus Perdata",
            kategori = "Litigasi",
            deskripsi = "Format standar surat kuasa khusus untuk beracara di Pengadilan Negeri.",
            isiTemplate = """
                SURAT KUASA KHUSUS

                Yang bertanda tangan di bawah ini:
                Nama     : [Nama Pemberi Kuasa]
                NIK      : [Nomor KTP]
                Alamat   : [Alamat Lengkap]
                Selanjutnya disebut PEMBERI KUASA.

                Dengan ini memberikan kuasa penuh dengan hak substitusi kepada:
                [Nama Advokat, S.H., M.H.]
                Advokat pada [Nama Kantor Hukum], beralamat di [Alamat Kantor].
                Selanjutnya disebut PENERIMA KUASA.

                KHUSUS
                Untuk dan atas nama Pemberi Kuasa mewakili serta mendampingi sebagai [Penggugat/Tergugat] di Pengadilan Negeri [Kota] dalam perkara [Jenis Perkara] melawan [Nama Pihak Lawan].

                Demikian Surat Kuasa Khusus ini dibuat dengan sebenarnya untuk dipergunakan sebagaimana mestinya.

                [Kota], [Tanggal]
                Pemberi Kuasa,              Penerima Kuasa,
                [Meterai Rp10.000]
                ([Nama])                    ([Nama Advokat])
            """.trimIndent()
        ),
        LegalTemplateEntry(
            id = "tpl_nda",
            judul = "Perjanjian Kerahasiaan (NDA)",
            kategori = "Korporasi",
            deskripsi = "Non-Disclosure Agreement ringkas untuk melindungi data bisnis dan informasi rahasia.",
            isiTemplate = """
                PERJANJIAN KERAHASIAAN (NON-DISCLOSURE AGREEMENT)

                Pada hari ini [Hari], tanggal [Tanggal], dibuat oleh dan antara:
                1. [Nama Pihak Pertama], selanjutnya disebut PIHAK PENGUNGKAP.
                2. [Nama Pihak Kedua], selanjutnya disebut PIHAK PENERIMA.

                Pasal 1 — Definisi Informasi Rahasia
                Informasi Rahasia mencakup seluruh data teknis, keuangan, strategi bisnis, daftar klien, kode sumber, dan dokumen lain yang diserahkan dalam rangka [Tujuan Kerja Sama].

                Pasal 2 — Kewajiban Kerahasiaan
                Pihak Penerima wajib menjaga kerahasiaan, tidak menggandakan, dan tidak mengungkapkan Informasi Rahasia kepada pihak ketiga tanpa persetujuan tertulis Pihak Pengungkap.

                Pasal 3 — Jangka Waktu
                Kewajiban ini berlaku selama [X] tahun sejak perjanjian ditandatangani.

                Pasal 4 — Penyelesaian Sengketa
                Setiap perselisihan diselesaikan secara musyawarah, dan apabila tidak tercapai mufakat diselesaikan melalui Pengadilan Negeri [Kota].
            """.trimIndent()
        ),
        LegalTemplateEntry(
            id = "tpl_mou",
            judul = "Nota Kesepahaman (MoU)",
            kategori = "Korporasi",
            deskripsi = "Kerangka kesepakatan awal kerja sama bisnis antar perusahaan sebelum kontrak definitif.",
            isiTemplate = """
                NOTA KESEPAHAMAN (MEMORANDUM OF UNDERSTANDING)
                Nomor: [Nomor Dokumen]

                Antara [PT A] dan [PT B] tentang [Judul Kerja Sama].

                1. Maksud & Tujuan: Menjajaki kerja sama strategis dalam bidang [Bidang Usaha].
                2. Ruang Lingkup: Pertukaran informasi awal, kajian kelayakan, dan penyusunan perjanjian definitif.
                3. Jangka Waktu: Berlaku selama [6/12] bulan sejak tanggal penandatanganan.
                4. Sifat Mengikat: Kecuali klausul kerahasiaan dan biaya, Nota Kesepahaman ini bersifat indikatif dan akan diatur lebih rinci dalam Perjanjian Kerja Sama (PKS).
            """.trimIndent()
        ),
        LegalTemplateEntry(
            id = "tpl_pks",
            judul = "Kerangka Perjanjian Kerja Sama (PKS)",
            kategori = "Korporasi",
            deskripsi = "Struktur klausul pokok perjanjian komersial sesuai Pasal 1320 & 1338 KUHPerdata.",
            isiTemplate = """
                PERJANJIAN KERJA SAMA [NAMA PROGRAM]

                I.   Komparisi Para Pihak & Kewenangan Bertindak
                II.  Latar Belakang (Premis / Recitals)
                III. Definisi & Ruang Lingkup Pekerjaan
                IV.  Hak & Kewajiban Masing-Masing Pihak
                V.   Nilai Kontrak, Tata Cara Pembayaran, & Pajak
                VI.  Jangka Waktu & Mekanisme Perpanjangan
                VII. Pernyataan & Jaminan (Representations & Warranties)
                VIII.Keadaan Memaksa (Force Majeure)
                IX.  Wanprestasi, Denda, & Pengakhiran Perjanjian
                X.   Perlindungan Data Pribadi & Kerahasiaan
                XI.  Hukum yang Berlaku & Domisili Hukum
                XII. Ketentuan Penutup & Tanda Tangan
            """.trimIndent()
        ),
        LegalTemplateEntry(
            id = "tpl_sewa",
            judul = "Perjanjian Sewa Menyewa Properti",
            kategori = "Perdata",
            deskripsi = "Draf pokok sewa rumah, ruko, atau ruang kantor dengan klausul deposit dan perbaikan.",
            isiTemplate = """
                PERJANJIAN SEWA MENYEWA

                Pihak Pertama (Pemilik) menyewakan kepada Pihak Kedua (Penyewa) objek berupa [Rumah/Ruko/Ruang Kantor] beralamat di [Alamat], luas [m²], berdasarkan sertifikat [SHM/SHGB No. ...].

                - Masa Sewa      : [Tanggal Mulai] s.d. [Tanggal Berakhir]
                - Harga Sewa     : Rp [Nominal] dibayar secara [Sekaligus/Tahunan]
                - Uang Jaminan   : Rp [Nominal] (dikembalikan setelah inspeksi akhir)
                - Perawatan      : Kerusakan struktur ditanggung Pemilik; pemeliharaan rutin, listrik, air, dan internet ditanggung Penyewa.
                - Larangan       : Penyewa dilarang mengalihkan/mensubsewakan tanpa izin tertulis Pemilik.
            """.trimIndent()
        ),
        LegalTemplateEntry(
            id = "tpl_gugatan",
            judul = "Sistematika Gugatan Wanprestasi",
            kategori = "Litigasi",
            deskripsi = "Kerangka baku penyusunan gugatan wanprestasi di Pengadilan Negeri.",
            isiTemplate = """
                [Kota], [Tanggal]
                Kepada Yth. Ketua Pengadilan Negeri [Kota]

                Perihal: Gugatan Wanprestasi

                1. Identitas Penggugat & Tergugat (beserta kuasa hukum)
                2. Posita / Duduk Perkara:
                   - Adanya perjanjian sah antara Penggugat dan Tergugat
                   - Kewajiban prestasi Tergugat & waktu jatuh tempo
                   - Bukti kelalaian / somasi yang telah dilayangkan
                   - Rincian kerugian materiil dan imateriil (bila ada)
                   - Permohonan sita jaminan & dwangsom (bila beralasan)
                3. Petitum Primair & Subsidair (Ex Aequo et Bono).
            """.trimIndent()
        ),
        LegalTemplateEntry(
            id = "tpl_rups",
            judul = "Kerangka Berita Acara RUPS LB",
            kategori = "Kenotariatan",
            deskripsi = "Daftar agenda dan syarat kuorum untuk Rapat Umum Pemegang Saham Luar Biasa.",
            isiTemplate = """
                CHECKLIST & KERANGKA BERITA ACARA RUPS LUAR BIASA
                PT [Nama Perseroan]

                - Verifikasi pemanggilan RUPS minimal 14 hari sebelum rapat (Pasal 82 UU PT).
                - Daftar hadir pemegang saham & penghitungan kuorum sesuai UU PT / Anggaran Dasar.
                - Agenda rapat: [Perubahan Pengurus / Pengalihan Saham / Perubahan Modal].
                - Pengambilan keputusan (musyawarah mufakat atau pemungutan suara).
                - Pemberian kuasa kepada Direksi untuk menyatakan keputusan dalam Akta Notaris & lapor ke Kemenkumham (AHU Online) maksimal 30 hari.
            """.trimIndent()
        ),
        LegalTemplateEntry(
            id = "tpl_lo",
            judul = "Template Struktur Legal Opinion",
            kategori = "Analisis",
            deskripsi = "Format baku penyusunan pendapat hukum untuk klien korporasi maupun individu.",
            isiTemplate = """
                PENDAPAT HUKUM (LEGAL OPINION)
                Nomor: [Nomor LO]
                Klien: [Nama Klien]

                I.   Pendahuluan & Pembatasan (Assumptions & Qualifications)
                II.  Posisi Kasus / Fakta Hukum
                III. Isu Hukum (Legal Issues)
                IV.  Dasar Hukum & Yurisprudensi Relevan
                V.   Analisis Hukum
                VI.  Kesimpulan & Rekomendasi Langkah Strategis
            """.trimIndent()
        ),
        LegalTemplateEntry(
            id = "tpl_tunda_eksekusi",
            judul = "Permohonan Penundaan Eksekusi",
            kategori = "Litigasi",
            deskripsi = "Kerangka surat permohonan penundaan pelaksanaan eksekusi ke Ketua Pengadilan Negeri.",
            isiTemplate = """
                Kepada Yth. Ketua Pengadilan Negeri [Kota]
                Perihal: Permohonan Penundaan Eksekusi Perkara No. [Nomor]

                Dengan hormat,
                Pemohon mengajukan permohonan penundaan pelaksanaan eksekusi dengan alasan kemanusiaan, adanya upaya hukum luar biasa (Peninjauan Kembali), dan/atau negosiasi penyelesaian damai yang sedang berlangsung dengan pihak Termohon.

                Dilampirkan bukti pendukung:
                1. Akta permohonan upaya hukum / surat penawaran damai.
                2. Kronologi singkat dampak kerugian yang tidak dapat dipulihkan.

                Hormat kami, [Nama Kuasa Hukum]
            """.trimIndent()
        )
    )
}
