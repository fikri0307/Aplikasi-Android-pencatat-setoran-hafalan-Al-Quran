package com.fikri.hafalanquran.ui.navigation

sealed class Route(val route: String) {
    data object Beranda : Route("beranda")
    data object DaftarSurah : Route("daftar_surah")
    data object DetailSurah : Route("detail_surah/{nomor}") {
        const val ARG_NOMOR = "nomor"
        fun createRoute(nomor: Int): String = "detail_surah/$nomor"
    }
    data object FormSetoran : Route("form_setoran?nomorSurah={nomorSurah}&id={id}") {
        const val ARG_NOMOR_SURAH = "nomorSurah"
        const val ARG_ID = "id"
        fun createRoute(nomorSurah: Int? = null, id: Long? = null): String {
            val params = buildList {
                if (nomorSurah != null) add("$ARG_NOMOR_SURAH=$nomorSurah")
                if (id != null) add("$ARG_ID=$id")
            }
            return if (params.isEmpty()) {
                "form_setoran"
            } else {
                "form_setoran?${params.joinToString("&")}"
            }
        }
    }
    data object ProgresJuz : Route("progres_juz")
}
