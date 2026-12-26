// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 OffPay

package com.offpay.icc.data

/**
 * Every bank the user can pick, in one place, used by Setup, Settings and Home.
 * Covers public sector, private, small finance, payments, foreign, regional
 * rural and major co-operative banks live on UPI / *99#. Ids of the original
 * ten banks are unchanged so saved selections keep working.
 */
object BankCatalog {
    const val DEFAULT_ID = "sbi"

    val all: List<Pair<String, String>> = listOf(
        // Public sector
        "sbi" to "State Bank of India",
        "pnb" to "Punjab National Bank",
        "bob" to "Bank of Baroda",
        "canara" to "Canara Bank",
        "union" to "Union Bank of India",
        "boi" to "Bank of India",
        "indian" to "Indian Bank",
        "cbi" to "Central Bank of India",
        "iob" to "Indian Overseas Bank",
        "uco" to "UCO Bank",
        "bom" to "Bank of Maharashtra",
        "psb" to "Punjab & Sind Bank",
        // Private
        "hdfc" to "HDFC Bank",
        "icici" to "ICICI Bank",
        "axis" to "Axis Bank",
        "kotak" to "Kotak Mahindra Bank",
        "indusind" to "IndusInd Bank",
        "yes" to "Yes Bank",
        "idbi" to "IDBI Bank",
        "idfc" to "IDFC FIRST Bank",
        "federal" to "Federal Bank",
        "bandhan" to "Bandhan Bank",
        "rbl" to "RBL Bank",
        "south_indian" to "South Indian Bank",
        "karur_vysya" to "Karur Vysya Bank",
        "kbl" to "Karnataka Bank",
        "city_union" to "City Union Bank",
        "tmb" to "Tamilnad Mercantile Bank",
        "dcb" to "DCB Bank",
        "csb" to "CSB Bank",
        "jk" to "Jammu & Kashmir Bank",
        "dhanlaxmi" to "Dhanlaxmi Bank",
        "nainital" to "Nainital Bank",
        // Small finance
        "au" to "AU Small Finance Bank",
        "equitas" to "Equitas Small Finance Bank",
        "ujjivan" to "Ujjivan Small Finance Bank",
        "jana" to "Jana Small Finance Bank",
        "suryoday" to "Suryoday Small Finance Bank",
        "esaf" to "ESAF Small Finance Bank",
        "utkarsh" to "Utkarsh Small Finance Bank",
        "capital" to "Capital Small Finance Bank",
        "fincare" to "Fincare Small Finance Bank",
        "north_east" to "North East Small Finance Bank",
        "shivalik" to "Shivalik Small Finance Bank",
        "unity" to "Unity Small Finance Bank",
        // Payments banks
        "airtel_pb" to "Airtel Payments Bank",
        "ippb" to "India Post Payments Bank",
        "paytm_pb" to "Paytm Payments Bank",
        "fino_pb" to "Fino Payments Bank",
        "jio_pb" to "Jio Payments Bank",
        "nsdl_pb" to "NSDL Payments Bank",
        // Foreign
        "sc" to "Standard Chartered Bank",
        "hsbc" to "HSBC",
        "citi" to "Citibank",
        "dbs" to "DBS Bank India",
        "deutsche" to "Deutsche Bank",
        // Regional rural
        "apgvb" to "Andhra Pradesh Grameena Vikas Bank",
        "aryavart" to "Aryavart Bank",
        "baroda_up" to "Baroda UP Bank",
        "baroda_rajasthan" to "Baroda Rajasthan Kshetriya Gramin Bank",
        "baroda_gujarat" to "Baroda Gujarat Gramin Bank",
        "kerala_gb" to "Kerala Gramin Bank",
        "karnataka_gb" to "Karnataka Gramin Bank",
        "karnataka_vgb" to "Karnataka Vikas Grameena Bank",
        "mp_gb" to "Madhya Pradesh Gramin Bank",
        "mgb" to "Maharashtra Gramin Bank",
        "pgb" to "Punjab Gramin Bank",
        "prathama_up" to "Prathama UP Gramin Bank",
        "rajasthan_mgb" to "Rajasthan Marudhara Gramin Bank",
        "saptagiri" to "Saptagiri Grameena Bank",
        "tngb" to "Tamil Nadu Grama Bank",
        "telangana_gb" to "Telangana Grameena Bank",
        "uttar_bihar" to "Uttar Bihar Gramin Bank",
        "dakshin_bihar" to "Dakshin Bihar Gramin Bank",
        "chhattisgarh_rgb" to "Chhattisgarh Rajya Gramin Bank",
        "odisha_gb" to "Odisha Gramya Bank",
        "paschim_banga" to "Paschim Banga Gramin Bank",
        "himachal_gb" to "Himachal Pradesh Gramin Bank",
        "jharkhand_rgb" to "Jharkhand Rajya Gramin Bank",
        "sarva_haryana" to "Sarva Haryana Gramin Bank",
        "assam_gvb" to "Assam Gramin Vikash Bank",
        // Co-operative
        "saraswat" to "Saraswat Co-operative Bank",
        "cosmos" to "Cosmos Co-operative Bank",
        "svc" to "SVC Co-operative Bank",
        "tjsb" to "TJSB Sahakari Bank",
        "abhyudaya" to "Abhyudaya Co-operative Bank",
        "bharat_coop" to "Bharat Co-operative Bank (Mumbai)",
        "kalupur" to "Kalupur Commercial Co-operative Bank",
        "apex_mp" to "MP Rajya Sahakari Bank",
        "other" to "Other bank"
    )

    private val names = all.toMap()

    fun nameFor(id: String): String = names[id] ?: names.getValue(DEFAULT_ID)

    fun contains(id: String): Boolean = names.containsKey(id)

    /** Case-insensitive match on name or id, keeping catalogue order. */
    fun search(query: String): List<Pair<String, String>> {
        val q = query.trim()
        if (q.isEmpty()) return all
        return all.filter { (id, name) -> name.contains(q, ignoreCase = true) || id.contains(q, ignoreCase = true) }
    }
}
