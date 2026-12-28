package com.example.data

object GameCatalog {
    val games: List<GameItem> = listOf(
        GameItem(
            id = "mahjong_emas",
            title = "MAHJONG WAYS",
            subtitle = "Ubin 5x5",
            category = GameCategory.ARCADE,
            artStyle = CardArtStyle.IMAGE_MAHJONG,
            gameMode = GameMode.MAHJONG,
            isHot = true,
            isMahjongPlayable = true,
        ),
        GameItem(
            id = "wild_bounty",
            title = "WILD BOUNTY",
            subtitle = "Wild x32",
            category = GameCategory.ARCADE,
            artStyle = CardArtStyle.IMAGE_BOUNTY,
            gameMode = GameMode.WILD_BOUNTY,
            isHot = true,
            isMahjongPlayable = true,
        ),
        GameItem(
            id = "petir_langit",
            title = "PETIR LANGIT",
            subtitle = "6x5 • x100",
            category = GameCategory.ARCADE,
            artStyle = CardArtStyle.IMAGE_THUNDER,
            gameMode = GameMode.GATES_THUNDER,
            isHot = true,
            isMahjongPlayable = true,
        ),
        GameItem(
            id = "harta_aztec",
            title = "HARTA AZTEC",
            subtitle = "6x5 Tumble",
            category = GameCategory.ARCADE,
            artStyle = CardArtStyle.IMAGE_AZTEC,
            gameMode = GameMode.GATES_THUNDER,
            isHot = true,
            isMahjongPlayable = true,
        ),
        GameItem(
            id = "roda_sultan",
            title = "KASINO 777",
            subtitle = "3-Reel Drum",
            category = GameCategory.SPIN,
            artStyle = CardArtStyle.IMAGE_ROYAL777,
            gameMode = GameMode.SLOT_777,
            isHot = true,
            isMahjongPlayable = true,
        ),
        GameItem(
            id = "naga_giok",
            title = "NAGA EMAS",
            subtitle = "Ubin Naga",
            category = GameCategory.ARCADE,
            artStyle = CardArtStyle.IMAGE_DRAGON,
            gameMode = GameMode.MAHJONG,
            isHot = true,
            isMahjongPlayable = true,
        ),
        GameItem(
            id = "raja_kera",
            title = "RAJA KERA",
            subtitle = "Rimba x32",
            category = GameCategory.ACTION,
            artStyle = CardArtStyle.IMAGE_MONKEY,
            gameMode = GameMode.WILD_BOUNTY,
            isHot = true,
            isMahjongPlayable = true,
        ),
        GameItem(
            id = "roket_kilat",
            title = "ROKET KILAT",
            subtitle = "Crash Live",
            category = GameCategory.CRASH,
            artStyle = CardArtStyle.IMAGE_ROCKET,
            gameMode = GameMode.CRASH_ROCKET,
            isHot = true,
            isMahjongPlayable = true,
        ),
        GameItem(
            id = "naga_samudra",
            title = "ROULETTE",
            subtitle = "Roda 0–36",
            category = GameCategory.SPIN,
            artStyle = CardArtStyle.IMAGE_OCEAN,
            gameMode = GameMode.ROULETTE,
            isHot = true,
            isMahjongPlayable = true,
        ),
        GameItem(
            id = "kartu_garuda",
            title = "BACCARAT",
            subtitle = "Meja Kartu",
            category = GameCategory.CARD,
            artStyle = CardArtStyle.IMAGE_CARDS,
            gameMode = GameMode.CARD_TABLE,
            isHot = true,
            isMahjongPlayable = true,
        ),
        GameItem(
            id = "permata_bintang",
            title = "MINES GEM",
            subtitle = "Tambang 5x5",
            category = GameCategory.ACTION,
            artStyle = CardArtStyle.IMAGE_GEMS,
            gameMode = GameMode.MINES,
            isHot = true,
            isMahjongPlayable = true,
        ),
        GameItem(
            id = "neko_hoky",
            title = "KUCING 777",
            subtitle = "Mesin Putar",
            category = GameCategory.SPIN,
            artStyle = CardArtStyle.IMAGE_NEKO,
            gameMode = GameMode.SLOT_777,
            isHot = true,
            isMahjongPlayable = true,
        ),
    )

    val depositPresets: List<DepositPreset> = listOf(
        DepositPreset(30_000L, 900L, "+900"),
        DepositPreset(50_000L, 2_000L, "+2,000"),
        DepositPreset(100_000L, 4_000L, "+4,000"),
        DepositPreset(200_000L, 10_000L, "+10,000"),
        DepositPreset(300_000L, 15_000L, "+15,000"),
        DepositPreset(500_000L, 25_000L, "+25,000"),
        DepositPreset(1_000_000L, 60_000L, "+60,000"),
        DepositPreset(3_000_000L, 210_000L, "+210,000"),
        DepositPreset(5_000_000L, 400_000L, "+400,000"),
        DepositPreset(10_000_000L, 900_000L, "+900,000"),
        DepositPreset(30_000_000L, 3_000_000L, "+3,000,000"),
        DepositPreset(50_000_000L, 5_000_000L, "+5,000,000"),
    )

    val promoOptions: List<PromoOption> = listOf(
        PromoOption(
            id = "promo_extra_max",
            title = "Extra Maks 5000000",
            description = "Top up lebih, bonus lebih: Extra Maks 5000000",
            bonusPercent = 10,
            maxBonus = 5_000_000L,
            minAmount = 30_000L,
        ),
        PromoOption(
            id = "promo_vip7_cashback",
            title = "Cashback VIP 7 (+20%)",
            description = "Khusus simulasi anggota VIP 7, bonus hingga 20%!",
            bonusPercent = 20,
            maxBonus = 2_000_000L,
            minAmount = 50_000L,
        ),
        PromoOption(
            id = "promo_no_promo",
            title = "Tanpa Promo",
            description = "Gunakan bonus standar dari tabel nominal.",
            bonusPercent = 0,
            maxBonus = 0L,
            minAmount = 0L,
        ),
    )

    val paymentMethods: List<PaymentMethod> = listOf(
        PaymentMethod("ewallet_sim", "E-Wallet Simulasi", "Instan Lokal", "Gratis"),
        PaymentMethod("bank_sim", "Transfer Bank Simulasi", "Virtual Account", "Gratis"),
        PaymentMethod("qris_sim", "QRIS Simulasi", "Scan Demo", "Gratis"),
        PaymentMethod("pulsa_sim", "Saldo Pulsa Simulasi", "Konversi Demo", "Gratis"),
    )

    val betSteps: List<Long> = listOf(20L, 50L, 100L, 250L, 500L, 1_000L, 2_500L, 5_000L, 10_000L)

    fun defaultLinkedAccounts(): List<LinkedAccount> = listOf(
        LinkedAccount(
            id = "acc_1",
            bankName = "DompetKU (Simulasi)",
            accountHolder = "Raka Nusantara",
            accountNumber = "0812-****-7890",
            accountType = "E-Wallet",
        ),
        LinkedAccount(
            id = "acc_2",
            bankName = "Bank Nusantara (Simulasi)",
            accountHolder = "Raka Nusantara",
            accountNumber = "8801-****-3341",
            accountType = "Bank",
        ),
    )

    fun defaultInboxMessages(): List<InboxMessage> = listOf(
        InboxMessage("m1", "Selamat Datang di VIP 7!", "Nikmati bonus simulasi harian dan akses penuh ke seluruh papan Mahjong Emas.", "Baru saja"),
        InboxMessage("m2", "Bonus Cashback 20% Aktif", "Ajak teman simulasi menggunakan kode NUSANTARA77 untuk klaim bonus koin.", "5 mnt lalu"),
        InboxMessage("m3", "Turnamen Papan Ubin", "Multiplier x5 tersedia pada setiap rangkaian cascade beruntun!", "18 mnt lalu"),
        InboxMessage("m4", "Tips Keamanan Dompet", "Ikat nomor ponsel simulasi di menu Dompet agar mudah mengelola brankas.", "45 mnt lalu"),
        InboxMessage("m5", "Pot Uang Terkumpul", "Saldo Pot Uang Anda siap diklaim kapan saja melalui modal Dompet.", "1 jam lalu"),
        InboxMessage("m6", "Update Tema Royal Gold", "Seluruh ubin Mahjong kini hadir dengan tampilan giok dan animasi tumble.", "2 jam lalu"),
        InboxMessage("m7", "Mode Turbo Tersedia", "Gunakan tombol Petir untuk mempercepat animasi putaran papan ubin.", "3 jam lalu"),
        InboxMessage("m8", "Hadiah Check-In Harian", "Klaim koin gratis harian melalui tab Menu setiap hari.", "5 jam lalu"),
        InboxMessage("m9", "Info Brankas Virtual", "Simpan koin virtual Anda di Brankas untuk menjaga saldo utama.", "Kemarin"),
        InboxMessage("m10", "Fitur Auto-Spin", "Pilih putar otomatis 10x, 25x, atau 50x langsung di bilah kontrol.", "Kemarin"),
        InboxMessage("m11", "Promo Top-Up Simulasi", "Dapatkan bonus ekstra hingga 5.000.000 koin virtual di tab Deposit.", "2 hari lalu"),
        InboxMessage("m12", "Info Prototipe Lokal", "Seluruh saldo dan transaksi adalah 100% simulasi lokal di perangkat ini.", "3 hari lalu"),
    )

    fun defaultPromoMissions(): List<PromoMission> = listOf(
        PromoMission("pr1", "Bonus Ajak Teman 20%", "Hadiah referral simulasi untuk undangan pertama Anda.", 25_000L),
        PromoMission("pr2", "Paket Sambutan VIP 7", "Koin simulasi eksklusif untuk pemain level VIP 7.", 50_000L),
        PromoMission("pr3", "Bonus Putaran Mahjong", "Bonus ekstra untuk mencoba fitur Cascade 5x4.", 15_000L),
        PromoMission("pr4", "Cashback Mingguan Simulasi", "Pengembalian koin virtual otomatis dari aktivitas mingguan.", 30_000L),
    )

    fun defaultTransactions(): List<TransactionRecord> = listOf(
        TransactionRecord("tx_1", "Bonus Awal VIP 7", 250_000L, 35_000L, "Sistem Lokal", "BONUS", "Hari ini, 09:12"),
        TransactionRecord("tx_2", "Simpanan Brankas", 500_000L, 0L, "Brankas Virtual", "VAULT", "Kemarin, 19:40"),
        TransactionRecord("tx_3", "Top-Up Simulasi", 100_000L, 4_000L, "E-Wallet Simulasi", "DEPOSIT", "Kemarin, 14:05"),
    )
}
