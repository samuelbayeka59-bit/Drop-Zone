package com.example.data.model

data class LegalDocument(
    val id: String,
    val titleFr: String,
    val titleEn: String,
    val bodyFr: String,
    val bodyEn: String
)

object LegalTexts {
    const val SUPPORT_EMAIL = "samuelbayeka59@gmail.com"
    const val POLICY_WEB_URL = "https://atelier-des-merveilles.pages.dev"
    const val WHATSAPP_SUPPORT_URL = "https://wa.me/237600000000"

    val documents: List<LegalDocument> = listOf(
        LegalDocument(
            id = "privacy",
            titleFr = "1. Politique de Confidentialité",
            titleEn = "1. Privacy Policy",
            bodyFr = """
                Dernière mise à jour : Décembre 2026 — DROP ZONE (Cameroun)
                Site officiel des politiques : $POLICY_WEB_URL

                1. DONNÉES COLLECTÉES (SANS EMAIL NI COMPTE GOOGLE)
                DROP ZONE n'exige ni adresse email, ni mot de passe, ni compte Google ou Facebook.
                Le jeu utilise uniquement :
                • L'identifiant technique unique de votre appareil (Device ID) pour reconnaître votre téléphone et restaurer automatiquement votre compte après réinstallation.
                • Votre pseudo choisi dans le jeu, votre avatar, vos pièces, diamants, armes, skins, statistiques de combat, liste d'amis par code et classement.

                2. UTILISATION ET PROTECTION DES DONNÉES
                Vos données sont stockées de manière sécurisée dans la base Firebase dédiée à DROP ZONE afin de sauvegarder votre progression, synchroniser vos amis par code et afficher le classement.
                Nous ne vendons JAMAIS vos données personnelles à des tiers.

                3. CONTACT
                Pour toute question sur la confidentialité : $SUPPORT_EMAIL
            """.trimIndent(),
            bodyEn = """
                Last updated: December 2026 — DROP ZONE (Cameroon)
                Official policy portal: $POLICY_WEB_URL

                1. DATA WE COLLECT (NO EMAIL, NO GOOGLE ACCOUNT)
                DROP ZONE never asks for an email address, password, Google account, or Facebook login.
                The game only collects:
                • Your device's unique technical identifier (Device ID) to automatically restore your progress if you reinstall the game.
                • Your chosen in-game nickname, character look, coins, diamonds, weapons, skins, match stats, friend codes, and leaderboard rank.

                2. DATA USE & PROTECTION
                Your progression is stored securely in DROP ZONE's dedicated Firebase database to sync your profile, friends, and rankings. We NEVER sell your personal data.

                3. CONTACT
                For privacy inquiries: $SUPPORT_EMAIL
            """.trimIndent()
        ),
        LegalDocument(
            id = "terms",
            titleFr = "2. Conditions d'Utilisation / CGU",
            titleEn = "2. Terms of Use",
            bodyFr = """
                En jouant à DROP ZONE, vous acceptez les présentes règles :
                • Triche, piratage (hack), modification de fichiers, exploitation de bugs et logiciels tiers sont strictement interdits.
                • Les insultes, menaces et comportements toxiques entraînent une suspension ou un bannissement définitif de l'ID de l'appareil.
                • Les achats de skins, armes, packs de vies ou diamants dans l'application sont définitifs et non remboursables.
                • Les parties se jouent toujours avec une connexion internet active.
            """.trimIndent(),
            bodyEn = """
                By playing DROP ZONE, you agree to the following terms:
                • Cheating, hacking, tampering with game files, or exploiting bugs is strictly prohibited.
                • Insults, harassment, and abusive behavior may lead to a permanent device-ID ban.
                • In-game purchases of outfits, weapons, life packs, or diamonds are final and non-refundable.
                • An active internet connection is required to play.
            """.trimIndent()
        ),
        LegalDocument(
            id = "mentions",
            titleFr = "3. Mentions Légales",
            titleEn = "3. Legal Notices",
            bodyFr = """
                • Nom du jeu : DROP ZONE
                • Créateur / Studio : Samuel Bayeka — Atelier des Merveilles Studio
                • Pays d'origine : Cameroun (237)
                • Email de contact : $SUPPORT_EMAIL
                • Pages politiques : $POLICY_WEB_URL
                • Hébergement & infrastructure : GitHub (mises à jour) & Google Firebase (sauvegarde par ID d'appareil).
            """.trimIndent(),
            bodyEn = """
                • Game Title: DROP ZONE
                • Creator / Studio: Samuel Bayeka — Atelier des Merveilles Studio
                • Country: Cameroon (237)
                • Contact Email: $SUPPORT_EMAIL
                • Policy Portal: $POLICY_WEB_URL
                • Hosting & Infrastructure: GitHub (updates) & Google Firebase (device-ID persistence).
            """.trimIndent()
        ),
        LegalDocument(
            id = "cookies",
            titleFr = "4. Politique des Cookies",
            titleEn = "4. Cookie Policy",
            bodyFr = """
                DROP ZONE utilise des identifiants locaux sécurisés (DataStore / préférences locales) équivalents aux cookies pour :
                • Mémoriser votre langue (Français / Anglais), vos réglages audio, graphiques et de sensibilité.
                • Maintenir la session liée à votre Device ID sans vous redemander votre pseudo.
                • Mesurer et afficher des bannières et vidéos publicitaires adaptées (Unity Ads), selon votre choix de consentement.
            """.trimIndent(),
            bodyEn = """
                DROP ZONE uses secure local storage identifiers (similar to cookies) to:
                • Remember your language, audio, graphics, and sensitivity settings.
                • Keep your Device ID session active without re-entering your nickname.
                • Deliver banner and rewarded video ads (Unity Ads) according to your consent preference.
            """.trimIndent()
        ),
        LegalDocument(
            id = "community",
            titleFr = "6. Règles de la Communauté",
            titleEn = "6. Community Rules",
            bodyFr = """
                • Zéro insulte, zéro racisme, zéro haine ethnique ou religieuse.
                • Zéro harcèlement envers les coéquipiers ou adversaires.
                • Zéro triche, aimbot ou alliance illégale en mode Solo.
                • Respectez tous les joueurs du Cameroun et du monde entier pour garder un jeu amusant et fair-play.
            """.trimIndent(),
            bodyEn = """
                • No insults, no racism, and no hate speech.
                • No harassment or bullying of teammates or opponents.
                • No cheating, aimbots, or illegal teaming in Solo mode.
                • Respect players from Cameroon and worldwide to keep DROP ZONE fair and fun.
            """.trimIndent()
        ),
        LegalDocument(
            id = "licenses",
            titleFr = "9. Licences et Crédits",
            titleEn = "9. Licenses & Credits",
            bodyFr = """
                • Technologies utilisées : Android Jetpack Compose, Firebase Firestore, GitHub Pages / Raw Manifest, OkHttp, Unity Ads.
                • Toutes les cartes inspirées des 10 villes du Cameroun (Douala, Yaoundé, Bafoussam, Garoua, Bamenda, Ngaoundéré, Kribi, Limbe, Maroua, Bertoua), illustrations, sons et textes appartiennent à DROP ZONE / Samuel Bayeka.
            """.trimIndent(),
            bodyEn = """
                • Built with Android Jetpack Compose, Firebase Firestore, GitHub, OkHttp, and Unity Ads.
                • All artwork, sound effects, and maps inspired by Cameroon's 10 cities belong to DROP ZONE / Samuel Bayeka.
            """.trimIndent()
        ),
        LegalDocument(
            id = "age",
            titleFr = "10. Informations sur l'Âge",
            titleEn = "10. Age Information",
            bodyFr = """
                DROP ZONE est conçu pour les joueurs âgés de 12 ans et plus (PEGI 12 / Teen).
                Si vous avez moins de 12 ans, demandez l'autorisation d'un parent ou tuteur légal avant de jouer, d'accepter les conditions ou d'utiliser les fonctions multijoueurs en ligne.
            """.trimIndent(),
            bodyEn = """
                DROP ZONE is intended for players aged 12 and older.
                If you are under 12, please ask a parent or legal guardian for permission before playing, accepting terms, or using online multiplayer features.
            """.trimIndent()
        )
    )
}
