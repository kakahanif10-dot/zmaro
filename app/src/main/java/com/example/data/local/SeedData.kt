package com.example.data.local

import com.example.data.model.CircleEntity
import com.example.data.model.CircleMemberEntity
import com.example.data.model.MessageEntity
import com.example.data.model.MessageType
import com.example.data.model.PatunganStatus
import com.example.data.model.PatunganTransactionEntity
import com.example.data.model.UserEntity

object SeedData {

    suspend fun populateIfEmpty(dao: ZmaroDao) {
        if (dao.countCircles() > 0) return

        val now = System.currentTimeMillis()
        val min = 60_000L
        val hour = 60 * min

        val seedHosts = listOf(
            UserEntity("host_raka", "Raka Pratama", "🦊", false, "FELLOW_GOLD", 98, 24, 9, "Badminton & trail runner around Batu.", "Batu"),
            UserEntity("host_nadia", "Nadia Kusuma", "🐼", false, "PHONE_VERIFIED", 96, 17, 6, "Specialty coffee nerd & book swapper.", "Malang"),
            UserEntity("host_kenji", "Kenji Tanaka", "🦉", false, "FELLOW_GOLD", 99, 31, 12, "AI builder hosting indie jam sessions.", "Jakarta"),
            UserEntity("host_sara", "Sara Putri", "🦋", false, "PHONE_VERIFIED", 95, 14, 5, "Plant collector & weekend board gamer.", "Bandung"),
            UserEntity("host_arief", "Arief Wijaya", "🦁", false, "PHONE_VERIFIED", 94, 11, 4, "Sunrise runner & beach coffee crew.", "Bali"),
            UserEntity("host_maya", "Maya Lin", "🐝", false, "FELLOW_GOLD", 99, 28, 10, "Community host across Singapore & Bali.", "Singapore"),
            UserEntity("host_hana", "Hana Sato", "🐱", false, "PHONE_VERIFIED", 97, 19, 7, "Matcha walks & book clubs in Tokyo.", "Tokyo"),
            UserEntity("host_liam", "Liam Mercer", "🐻", false, "PHONE_VERIFIED", 96, 15, 5, "Hyde Park runs & cozy pub board games.", "London")
        )
        seedHosts.forEach { dao.upsertUser(it) }

        val circles = listOf(
            CircleEntity(
                id = "circle_batu_badminton",
                emoji = "🏸",
                title = "Main Badminton Santai Sore Ini",
                description = "Friendly doubles rotation for all levels! Shuttlecocks & court 2 already booked, just bring your racket and good vibes.",
                cityName = "Batu",
                countryName = "Indonesia",
                countryFlag = "🇮🇩",
                microLocation = "GOR Ganesha, Batu",
                mapsQuery = "GOR Ganesha Batu",
                latitude = -7.8712,
                longitude = 112.5267,
                startTimeMillis = now + 22 * min, // Within check-in window!
                timeLabel = "Today, 16:30 WIB",
                categoryId = "BADMINTON",
                hostId = "host_raka",
                hostName = "Raka Pratama",
                hostEmoji = "🦊",
                hostVerified = true,
                hostTrustScore = 98,
                maxSpots = 6,
                patunganPerPersonIdr = 25000,
                patunganLabel = "Court 2 rental + Yonex shuttles"
            ),
            CircleEntity(
                id = "circle_batu_coffee",
                emoji = "☕",
                title = "Sunset Kopi & Real Stories",
                description = "No laptops, no small talk—just 5 curious locals sharing creative projects and life stories over manual brew.",
                cityName = "Batu",
                countryName = "Indonesia",
                countryFlag = "🇮🇩",
                microLocation = "De Klein Coffee, Batu",
                mapsQuery = "De Klein Coffee Batu",
                latitude = -7.8645,
                longitude = 112.5191,
                startTimeMillis = now + 2 * hour,
                timeLabel = "Today, 18:15 WIB",
                categoryId = "COFFEE",
                hostId = "host_nadia",
                hostName = "Nadia Kusuma",
                hostEmoji = "🐼",
                hostVerified = true,
                hostTrustScore = 96,
                maxSpots = 5,
                patunganPerPersonIdr = 0,
                patunganLabel = ""
            ),
            CircleEntity(
                id = "circle_batu_run",
                emoji = "🏃",
                title = "Fresh Air 5K Morning Jog",
                description = "Easy 6:30/km conversational pace loop around Alun-Alun Batu, followed by warm soy milk & toast.",
                cityName = "Batu",
                countryName = "Indonesia",
                countryFlag = "🇮🇩",
                microLocation = "Alun-Alun Kota Batu (Fountain)",
                mapsQuery = "Alun Alun Kota Batu",
                latitude = -7.8711,
                longitude = 112.5270,
                startTimeMillis = now + 14 * hour,
                timeLabel = "Tomorrow, 06:15 WIB",
                categoryId = "RUN",
                hostId = "host_raka",
                hostName = "Raka Pratama",
                hostEmoji = "🦊",
                hostVerified = true,
                hostTrustScore = 98,
                maxSpots = 8,
                patunganPerPersonIdr = 0,
                patunganLabel = ""
            ),
            CircleEntity(
                id = "circle_malang_coffee",
                emoji = "☕",
                title = "Indie Makers & Espresso Jam",
                description = "Show what you're building or sketching this month. Friendly critique, zero ego, great V60.",
                cityName = "Malang",
                countryName = "Indonesia",
                countryFlag = "🇮🇩",
                microLocation = "Nakoa Cafe Dinoyo, Malang",
                mapsQuery = "Nakoa Cafe Dinoyo Malang",
                latitude = -7.9432,
                longitude = 112.6152,
                startTimeMillis = now + 90 * min,
                timeLabel = "Today, 17:30 WIB",
                categoryId = "TECH",
                hostId = "host_nadia",
                hostName = "Nadia Kusuma",
                hostEmoji = "🐼",
                hostVerified = true,
                hostTrustScore = 96,
                maxSpots = 6,
                patunganPerPersonIdr = 0,
                patunganLabel = ""
            ),
            CircleEntity(
                id = "circle_malang_books",
                emoji = "📚",
                title = "Blind Book Swap & Matcha",
                description = "Wrap one favorite book with 3 teaser clues on sticky notes. Trade & chat for 90 minutes.",
                cityName = "Malang",
                countryName = "Indonesia",
                countryFlag = "🇮🇩",
                microLocation = "Taman Slamet Gazebo, Malang",
                mapsQuery = "Taman Slamet Malang",
                latitude = -7.9735,
                longitude = 112.6254,
                startTimeMillis = now + 4 * hour,
                timeLabel = "Today, 20:00 WIB",
                categoryId = "BOOKS",
                hostId = "host_sara",
                hostName = "Sara Putri",
                hostEmoji = "🦋",
                hostVerified = true,
                hostTrustScore = 95,
                maxSpots = 6,
                patunganPerPersonIdr = 15000,
                patunganLabel = "Matcha & snacks sharing"
            ),
            CircleEntity(
                id = "circle_jakarta_tech",
                emoji = "💻",
                title = "AI Builders & Product Demo Table",
                description = "Small table of 6 founders, engineers, and designers demoing real prototypes—no pitch decks allowed.",
                cityName = "Jakarta",
                countryName = "Indonesia",
                countryFlag = "🇮🇩",
                microLocation = "Kopi Kalyan Senopati, Jakarta",
                mapsQuery = "Kopi Kalyan Senopati Jakarta",
                latitude = -6.2356,
                longitude = 106.8095,
                startTimeMillis = now + 25 * min,
                timeLabel = "Today, 16:45 WIB",
                categoryId = "TECH",
                hostId = "host_kenji",
                hostName = "Kenji Tanaka",
                hostEmoji = "🦉",
                hostVerified = true,
                hostTrustScore = 99,
                maxSpots = 6,
                patunganPerPersonIdr = 35000,
                patunganLabel = "Reserved long table + fries"
            ),
            CircleEntity(
                id = "circle_jakarta_badminton",
                emoji = "🏸",
                title = "After-Work Badminton SCBD",
                description = "Smash away the week's stress! Intermediate-friendly mixed doubles, court 4 booked.",
                cityName = "Jakarta",
                countryName = "Indonesia",
                countryFlag = "🇮🇩",
                microLocation = "GOR Bulungan, Jakarta Selatan",
                mapsQuery = "GOR Bulungan Jakarta",
                latitude = -6.2423,
                longitude = 106.7966,
                startTimeMillis = now + 3 * hour,
                timeLabel = "Today, 19:00 WIB",
                categoryId = "BADMINTON",
                hostId = "host_kenji",
                hostName = "Kenji Tanaka",
                hostEmoji = "🦉",
                hostVerified = true,
                hostTrustScore = 99,
                maxSpots = 6,
                patunganPerPersonIdr = 45000,
                patunganLabel = "Court 4 + shuttlecocks"
            ),
            CircleEntity(
                id = "circle_bandung_games",
                emoji = "🎲",
                title = "Catan, Splendor & Cold Brew",
                description = "Beginners welcome—we teach rules in 5 minutes! Table reserved at the garden patio.",
                cityName = "Bandung",
                countryName = "Indonesia",
                countryFlag = "🇮🇩",
                microLocation = "Two Hands Full Dago, Bandung",
                mapsQuery = "Two Hands Full Dago Bandung",
                latitude = -6.8851,
                longitude = 107.6134,
                startTimeMillis = now + 2 * hour,
                timeLabel = "Today, 18:30 WIB",
                categoryId = "GAMES",
                hostId = "host_sara",
                hostName = "Sara Putri",
                hostEmoji = "🦋",
                hostVerified = true,
                hostTrustScore = 95,
                maxSpots = 5,
                patunganPerPersonIdr = 30000,
                patunganLabel = "Board game table deposit"
            ),
            CircleEntity(
                id = "circle_bali_plants",
                emoji = "🪴",
                title = "Monstera Cuttings & Morning Brew",
                description = "Bring a healthy plant cutting or spare terracotta pot to swap with fellow Canggu plant nerds.",
                cityName = "Bali",
                countryName = "Indonesia",
                countryFlag = "🇮🇩",
                microLocation = "Crate Cafe Canggu, Bali",
                mapsQuery = "Crate Cafe Canggu Bali",
                latitude = -8.6478,
                longitude = 115.1385,
                startTimeMillis = now + 15 * hour,
                timeLabel = "Tomorrow, 08:30 WITA",
                categoryId = "PLANTS",
                hostId = "host_arief",
                hostName = "Arief Wijaya",
                hostEmoji = "🦁",
                hostVerified = true,
                hostTrustScore = 94,
                maxSpots = 6,
                patunganPerPersonIdr = 0,
                patunganLabel = ""
            ),
            CircleEntity(
                id = "circle_singapore_run",
                emoji = "🏃",
                title = "Marina Bay Sunset 6K Crew",
                description = "Scenic waterfront pace 6:00/km starting outside ArtScience Museum. Bag drop at cafe nearby.",
                cityName = "Singapore",
                countryName = "Singapore",
                countryFlag = "🇸🇬",
                microLocation = "ArtScience Museum Plaza",
                mapsQuery = "ArtScience Museum Singapore",
                latitude = 1.2863,
                longitude = 103.8593,
                startTimeMillis = now + 1 * hour,
                timeLabel = "Today, 18:00 SGT",
                categoryId = "RUN",
                hostId = "host_maya",
                hostName = "Maya Lin",
                hostEmoji = "🐝",
                hostVerified = true,
                hostTrustScore = 99,
                maxSpots = 8,
                patunganPerPersonIdr = 0,
                patunganLabel = ""
            ),
            CircleEntity(
                id = "circle_tokyo_coffee",
                emoji = "☕",
                title = "Yoyogi Park Pour-Over & Sketches",
                description = "Grab a takeaway coffee in Tomigaya and sketch or chat by the park benches for an hour.",
                cityName = "Tokyo",
                countryName = "Japan",
                countryFlag = "🇯🇵",
                microLocation = "Fuglen Tokyo, Shibuya",
                mapsQuery = "Fuglen Tokyo Shibuya",
                latitude = 35.6673,
                longitude = 139.6889,
                startTimeMillis = now + 3 * hour,
                timeLabel = "Today, 17:00 JST",
                categoryId = "COFFEE",
                hostId = "host_hana",
                hostName = "Hana Sato",
                hostEmoji = "🐱",
                hostVerified = true,
                hostTrustScore = 97,
                maxSpots = 5,
                patunganPerPersonIdr = 0,
                patunganLabel = ""
            ),
            CircleEntity(
                id = "circle_london_games",
                emoji = "🎲",
                title = "Soho Tabletop & Tea Circle",
                description = "Quick party & strategy games (Wavelength, Azul) with 6 friendly Londoners.",
                cityName = "London",
                countryName = "United Kingdom",
                countryFlag = "🇬🇧",
                microLocation = "Draughts Waterloo, London",
                mapsQuery = "Draughts Waterloo London",
                latitude = 51.5015,
                longitude = -0.1114,
                startTimeMillis = now + 5 * hour,
                timeLabel = "Today, 19:30 GMT",
                categoryId = "GAMES",
                hostId = "host_liam",
                hostName = "Liam Mercer",
                hostEmoji = "🐻",
                hostVerified = true,
                hostTrustScore = 96,
                maxSpots = 6,
                patunganPerPersonIdr = 85000,
                patunganLabel = "Table booking share"
            )
        )
        dao.insertCircles(circles)

        val members = listOf(
            // Batu Badminton (4/6 spots filled!)
            CircleMemberEntity("m_bb_1", "circle_batu_badminton", "host_raka", "Raka Pratama", "🦊", true, 98, isCheckedIn = true, checkedInAt = now - 5 * min, patunganStatus = PatunganStatus.PAID.name, joinedAt = now - 4 * hour),
            CircleMemberEntity("m_bb_2", "circle_batu_badminton", "guest_dina", "Dina A.", "🐨", true, 95, isCheckedIn = false, patunganStatus = PatunganStatus.PAID.name, joinedAt = now - 3 * hour),
            CircleMemberEntity("m_bb_3", "circle_batu_badminton", "guest_bima", "Bima S.", "🐸", false, 89, isCheckedIn = false, patunganStatus = PatunganStatus.PENDING.name, joinedAt = now - 2 * hour),
            CircleMemberEntity("m_bb_4", "circle_batu_badminton", "guest_tara", "Tara W.", "🐣", true, 97, isCheckedIn = false, patunganStatus = PatunganStatus.PAID.name, joinedAt = now - 1 * hour),

            // Batu Coffee (3/5)
            CircleMemberEntity("m_bc_1", "circle_batu_coffee", "host_nadia", "Nadia Kusuma", "🐼", true, 96, patunganStatus = PatunganStatus.NONE.name, joinedAt = now - 3 * hour),
            CircleMemberEntity("m_bc_2", "circle_batu_coffee", "guest_eko", "Eko R.", "🐢", false, 91, patunganStatus = PatunganStatus.NONE.name, joinedAt = now - 2 * hour),
            CircleMemberEntity("m_bc_3", "circle_batu_coffee", "guest_lia", "Lia M.", "🐰", true, 98, patunganStatus = PatunganStatus.NONE.name, joinedAt = now - 1 * hour),

            // Batu Run (5/8)
            CircleMemberEntity("m_br_1", "circle_batu_run", "host_raka", "Raka Pratama", "🦊", true, 98, joinedAt = now - 5 * hour),
            CircleMemberEntity("m_br_2", "circle_batu_run", "guest_yogi", "Yogi P.", "🐯", true, 93, joinedAt = now - 4 * hour),
            CircleMemberEntity("m_br_3", "circle_batu_run", "guest_nina", "Nina K.", "🐥", false, 88, joinedAt = now - 3 * hour),
            CircleMemberEntity("m_br_4", "circle_batu_run", "guest_farhan", "Farhan", "🦅", true, 96, joinedAt = now - 2 * hour),
            CircleMemberEntity("m_br_5", "circle_batu_run", "guest_sinta", "Sinta L.", "🦋", true, 97, joinedAt = now - 1 * hour),

            // Malang Coffee (3/6)
            CircleMemberEntity("m_mc_1", "circle_malang_coffee", "host_nadia", "Nadia Kusuma", "🐼", true, 96, joinedAt = now - 3 * hour),
            CircleMemberEntity("m_mc_2", "circle_malang_coffee", "guest_adi", "Adi Tech", "🐙", true, 94, joinedAt = now - 2 * hour),
            CircleMemberEntity("m_mc_3", "circle_malang_coffee", "guest_putri", "Putri UI", "🐝", false, 90, joinedAt = now - 1 * hour),

            // Malang Books (4/6)
            CircleMemberEntity("m_mb_1", "circle_malang_books", "host_sara", "Sara Putri", "🦋", true, 95, patunganStatus = PatunganStatus.PAID.name, joinedAt = now - 3 * hour),
            CircleMemberEntity("m_mb_2", "circle_malang_books", "guest_vina", "Vina R.", "🐨", true, 96, patunganStatus = PatunganStatus.PAID.name, joinedAt = now - 2 * hour),
            CircleMemberEntity("m_mb_3", "circle_malang_books", "guest_galih", "Galih", "🦊", false, 87, patunganStatus = PatunganStatus.PENDING.name, joinedAt = now - 1 * hour),
            CircleMemberEntity("m_mb_4", "circle_malang_books", "guest_desi", "Desi N.", "🐣", true, 98, patunganStatus = PatunganStatus.PAID.name, joinedAt = now - 30 * min),

            // Jakarta Tech (4/6)
            CircleMemberEntity("m_jt_1", "circle_jakarta_tech", "host_kenji", "Kenji Tanaka", "🦉", true, 99, isCheckedIn = true, checkedInAt = now - 8 * min, patunganStatus = PatunganStatus.PAID.name, joinedAt = now - 4 * hour),
            CircleMemberEntity("m_jt_2", "circle_jakarta_tech", "guest_rei", "Rei K.", "🦁", true, 97, patunganStatus = PatunganStatus.PAID.name, joinedAt = now - 3 * hour),
            CircleMemberEntity("m_jt_3", "circle_jakarta_tech", "guest_budi", "Budi Dev", "🐸", false, 92, patunganStatus = PatunganStatus.PENDING.name, joinedAt = now - 2 * hour),
            CircleMemberEntity("m_jt_4", "circle_jakarta_tech", "guest_clara", "Clara PM", "🐝", true, 96, patunganStatus = PatunganStatus.PAID.name, joinedAt = now - 1 * hour),

            // Remaining circles
            CircleMemberEntity("m_jb_1", "circle_jakarta_badminton", "host_kenji", "Kenji Tanaka", "🦉", true, 99, patunganStatus = PatunganStatus.PAID.name),
            CircleMemberEntity("m_jb_2", "circle_jakarta_badminton", "guest_angga", "Angga", "🐯", true, 95, patunganStatus = PatunganStatus.PAID.name),
            CircleMemberEntity("m_bg_1", "circle_bandung_games", "host_sara", "Sara Putri", "🦋", true, 95, patunganStatus = PatunganStatus.PAID.name),
            CircleMemberEntity("m_bg_2", "circle_bandung_games", "guest_rezky", "Rezky", "🐼", true, 94, patunganStatus = PatunganStatus.PAID.name),
            CircleMemberEntity("m_bg_3", "circle_bandung_games", "guest_intan", "Intan", "🐰", false, 90, patunganStatus = PatunganStatus.PENDING.name),
            CircleMemberEntity("m_bp_1", "circle_bali_plants", "host_arief", "Arief Wijaya", "🦁", true, 94),
            CircleMemberEntity("m_bp_2", "circle_bali_plants", "guest_mila", "Mila", "🌿", true, 97),
            CircleMemberEntity("m_sr_1", "circle_singapore_run", "host_maya", "Maya Lin", "🐝", true, 99),
            CircleMemberEntity("m_sr_2", "circle_singapore_run", "guest_wei", "Wei Jie", "🦊", true, 96),
            CircleMemberEntity("m_sr_3", "circle_singapore_run", "guest_priya", "Priya", "🐣", true, 95),
            CircleMemberEntity("m_tc_1", "circle_tokyo_coffee", "host_hana", "Hana Sato", "🐱", true, 97),
            CircleMemberEntity("m_tc_2", "circle_tokyo_coffee", "guest_sora", "Sora", "🦉", true, 94),
            CircleMemberEntity("m_lg_1", "circle_london_games", "host_liam", "Liam Mercer", "🐻", true, 96, patunganStatus = PatunganStatus.PAID.name),
            CircleMemberEntity("m_lg_2", "circle_london_games", "guest_chloe", "Chloe", "🦋", true, 98, patunganStatus = PatunganStatus.PAID.name)
        )
        dao.insertMembers(members)

        val messages = listOf(
            MessageEntity(
                id = "msg_bb_1",
                circleId = "circle_batu_badminton",
                senderId = "system",
                senderName = "zmaro",
                senderEmoji = "✨",
                senderVerified = true,
                content = "Welcome to 🏸 Main Badminton Santai Sore Ini! Capped at 6 fellows. Circle auto-archives 24h after meetup.",
                type = MessageType.ICEBREAKER.name,
                reactionsSummary = "🔥:3,🙌:2",
                createdAt = now - 90 * min
            ),
            MessageEntity(
                id = "msg_bb_2",
                circleId = "circle_batu_badminton",
                senderId = "host_raka",
                senderName = "Raka Pratama",
                senderEmoji = "🦊",
                senderVerified = true,
                content = "Halo semuanya! Court 2 udah di-book ya, yang belum punya raket bilang aja aku bawa cadangan 2 kok 🙌",
                type = MessageType.TEXT.name,
                reactionsSummary = "❤️:4,🏸:2",
                createdAt = now - 35 * min
            ),
            MessageEntity(
                id = "msg_bb_3",
                circleId = "circle_batu_badminton",
                senderId = "guest_dina",
                senderName = "Dina A.",
                senderEmoji = "🐨",
                senderVerified = true,
                content = "Aku udah patungan QRIS barusan ya! Sampai ketemu di GOR Ganesha 15 menit lagi.",
                type = MessageType.TEXT.name,
                reactionsSummary = "✅:3",
                createdAt = now - 18 * min
            ),
            MessageEntity(
                id = "msg_bb_4",
                circleId = "circle_batu_badminton",
                senderId = "host_raka",
                senderName = "Raka Pratama",
                senderEmoji = "🦊",
                senderVerified = true,
                content = "📍 I'm Here! Checked in at GOR Ganesha, Batu (+2% Trust Score)",
                type = MessageType.CHECKIN.name,
                createdAt = now - 5 * min
            ),
            MessageEntity(
                id = "msg_bc_1",
                circleId = "circle_batu_coffee",
                senderId = "host_nadia",
                senderName = "Nadia Kusuma",
                senderEmoji = "🐼",
                senderVerified = true,
                content = "Welcome! We're grabbing the sunny outdoor wooden table near the pine trees ☕🌿",
                type = MessageType.TEXT.name,
                reactionsSummary = "☕:3",
                createdAt = now - 40 * min
            ),
            MessageEntity(
                id = "msg_jt_1",
                circleId = "circle_jakarta_tech",
                senderId = "host_kenji",
                senderName = "Kenji Tanaka",
                senderEmoji = "🦉",
                senderVerified = true,
                content = "At the long communal table upstairs! Bring whatever rough prototype or idea you're excited about 💻✨",
                type = MessageType.TEXT.name,
                reactionsSummary = "🚀:4",
                createdAt = now - 12 * min
            )
        )
        dao.insertMessages(messages)

        dao.insertTransactions(
            listOf(
                PatunganTransactionEntity(
                    id = "tx_seed_1",
                    circleId = "circle_batu_badminton",
                    circleTitle = "🏸 Main Badminton Santai Sore Ini",
                    userId = "guest_dina",
                    userName = "Dina A.",
                    amountIdr = 25000,
                    method = "QRIS",
                    status = PatunganStatus.PAID.name,
                    referenceCode = "ZMR-841209",
                    createdAt = now - 19 * min
                )
            )
        )
    }
}
