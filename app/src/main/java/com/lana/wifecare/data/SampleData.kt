package com.lana.wifecare.data

object ToolkitGenerator {

    fun getDefaultTasks(): List<DailyCareTask> = emptyList()

    fun getDefaultAnniversaries(): List<AnniversaryItem> = emptyList()

    fun getDefaultWishlist(): List<WishlistItem> = emptyList()

    fun getDefaultGifts(): List<GiftRecord> = emptyList()

    fun buildPersonalizedQuotes(profile: WifeProfile): List<RomanticQuote> {
        val nickname = profile.nickname.ifBlank { "vợ yêu" }
        val favoriteFood = profile.favoriteFoods.split(",").firstOrNull()?.trim()?.ifBlank { "món ăn yêu thích" } ?: "món ăn yêu thích"
        val note = profile.generalNotes.takeIf { it.isNotBlank() } ?: "em là niềm vui của anh"

        return listOf(
            RomanticQuote(category = "Buổi sáng", message = "Chào buổi sáng $nickname! Anh muốn em biết rằng mỗi ngày thức dậy bên em là điều tuyệt vời nhất. Hôm nay anh mong em có một ngày tràn đầy năng lượng và hạnh phúc nhé."),
            RomanticQuote(category = "Hỏi thăm", message = "Anh vừa nghĩ đến em, muốn hỏi em đã ăn $favoriteFood chưa và có cần anh mang món gì cho em không? Anh luôn nhớ em và muốn chăm sóc em thật tốt."),
            RomanticQuote(category = "Khen ngợi", message = "$nickname hôm nay xinh xắn, dịu dàng và đáng yêu đến mức anh không thể rời mắt khỏi em. Em là người làm cuộc sống của anh thêm ý nghĩa mỗi ngày."),
            RomanticQuote(category = "Xin lỗi & Làm hòa", message = "Anh biết hôm nay em có thể buồn hoặc khó chịu. Xin lỗi vì đã làm em thất vọng. Anh muốn ở bên em, lắng nghe và làm em vui trở lại."),
            RomanticQuote(category = "Tri ân", message = "Cảm ơn em vì đã ở đó, vì đã tin anh, hiểu anh và khiến cuộc sống của anh trở nên đẹp hơn. $note Anh luôn biết ơn em."),
            RomanticQuote(category = "Buổi tối", message = "Tối nay anh muốn dành thời gian cho em, nghe em kể chuyện, ôm em thật chặt và nhắc em rằng anh yêu em rất nhiều.")
        )
    }

    fun buildPersonalizedDateIdeas(profile: WifeProfile): List<DateIdea> {
        val nickname = profile.nickname.ifBlank { "vợ yêu" }
        val favoriteFood = profile.favoriteFoods.split(",").firstOrNull()?.trim()?.ifBlank { "món ăn yêu thích" } ?: "món ăn yêu thích"
        val perfumeHint = profile.favoritePerfume.split("/").firstOrNull()?.trim()?.ifBlank { "mùi hương dịu" } ?: "mùi hương dịu"

        return listOf(
            DateIdea(
                title = "Bữa tối lãng mạn theo phong cách $nickname",
                description = "Chuẩn bị một bữa tối nhỏ, mở nhạc dịu, để $favoriteFood làm món ăn chính và tặng cho em một đêm chỉ có hai người, thật thư giãn và bền lâu.",
                category = "Lãng mạn",
                budget = "Vừa phải"
            ),
            DateIdea(
                title = "Dạo phố cùng em và dừng ở quán yêu thích",
                description = "Đi dạo quanh nơi em thích, ghé quán có $perfumeHint, uống đồ uống yêu thích và trò chuyện như lúc mới yêu. Một buổi hẹn hò đơn giản nhưng rất đẹp.",
                category = "Bình dị",
                budget = "Tiết kiệm"
            ),
            DateIdea(
                title = "Ngày đi chơi theo sở thích của em",
                description = "Theo đúng phong cách của em: dành một buổi chiều cho hoạt động em thích nhất, từ đi chợ, đi cafe, đến đi mua đồ hoặc ngắm phố cùng nhau. Điều quan trọng là em cảm thấy được yêu thương.",
                category = "Trải nghiệm",
                budget = "Vừa phải"
            )
        )
    }

    fun getRomanticQuotes(profile: WifeProfile): List<RomanticQuote> = buildPersonalizedQuotes(profile)

    fun getDateIdeas(profile: WifeProfile): List<DateIdea> = buildPersonalizedDateIdeas(profile)

    fun getCyclePhaseInfo(dayOfCycle: Int): CyclePhaseInfo {
        return when {
            dayOfCycle in 1..5 -> CyclePhaseInfo(
                type = CyclePhaseType.MENSTRUAL,
                title = "Kỳ Đèn Đỏ (Hành kinh)",
                emoji = "🩸",
                durationText = "Ngày $dayOfCycle / 5 (Kỳ kinh nguyệt)",
                wifeState = "Cơ thể mất máu, mệt mỏi, đau bụng dưới, nhức mỏi lưng, dễ xúc động hoặc cáu gắt do suy giảm hormone.",
                husbandAdvice = "CHẾ ĐỘ CƯNG CHIỀU TỐI ĐA! Chuẩn bị nước gừng đường nâu ấm, túi chườm nóng đặt lên bụng vợ, gánh vác việc nặng và việc nhà. Tuyệt đối không để nàng chạm nước lạnh lâu!",
                carePriority = "Mức độ chăm sóc: Khẩn cấp & Tối đa (100%)",
                recommendedFoods = "Trà gừng ấm, súp gà nóng, socola đen, canh rong biển thịt bò, hạt ngũ cốc, nước ấm."
            )
            dayOfCycle in 6..11 -> CyclePhaseInfo(
                type = CyclePhaseType.FOLLICULAR,
                title = "Giai đoạn Tươi Mới (Sau kỳ)",
                emoji = "✨",
                durationText = "Ngày $dayOfCycle (Giai đoạn Hoàng kim)",
                wifeState = "Estrogen tăng cao! Vợ đang tràn đầy năng lượng, làn da rạng rỡ, tâm trạng tươi vui, yêu đời và năng động nhất trong tháng.",
                husbandAdvice = "Thời điểm vàng để hẹn hò! Rủ vợ đi chơi, dạo phố, chụp ảnh cho nàng, cùng nhau đi ăn quán ngon mới hoặc đi du lịch ngắn ngày. Khen ngợi vẻ đẹp của nàng!",
                carePriority = "Mức độ chăm sóc: Lãng mạn & Đồng hành (80%)",
                recommendedFoods = "Salad tươi, hải sản, sinh tố hoa quả, món nướng hoặc lẩu vui vẻ."
            )
            dayOfCycle in 12..16 -> CyclePhaseInfo(
                type = CyclePhaseType.OVULATION,
                title = "Giai đoạn Rụng Trứng",
                emoji = "🌸",
                durationText = "Ngày $dayOfCycle (Cực kỳ quyến rũ)",
                wifeState = "Cảm xúc thăng hoa, nữ tính, tự tin và cuốn hút nhất. Nhu cầu gắn kết tình cảm vợ chồng ở mức cao nhất.",
                husbandAdvice = "Tạo bất ngờ ngọt ngào! Tặng hoa tươi, thì thầm những lời âu yếm, tổ chức buổi tối nến và rượu vang lãng mạn chỉ có hai người.",
                carePriority = "Mức độ chăm sóc: Tình cảm & Gắn kết (90%)",
                recommendedFoods = "Món ăn giàu chất xơ, bơ dầm, cá hồi áp chảo, dâu tây, socola."
            )
            else -> CyclePhaseInfo(
                type = CyclePhaseType.LUTEAL_PMS,
                title = "Giai đoạn Tiền Kinh Nguyệt (PMS)",
                emoji = "💆",
                durationText = "Ngày $dayOfCycle (Nhạy cảm & Cần nhẫn nại)",
                wifeState = "Progesterone tăng rồi giảm đột ngột. Vợ dễ cáu gắt vô cớ, đầy hơi, căng tức ngực, lo âu, thèm ngọt và rất dễ tủi thân.",
                husbandAdvice = "BÍ KÍP SINH TỒN CỦA CHỒNG: Kiên nhẫn x200! Không bao giờ tranh cãi đúng sai lúc này. Ôm nàng khi nàng nhõng nhẽo, mua bánh ngọt/trà sữa, xoa bóp vai gáy khi nàng mệt.",
                carePriority = "Mức độ chăm sóc: Nhẫn nại & Thấu hiểu (95%)",
                recommendedFoods = "Sữa ấm, chuối, trà hoa cúc, bánh ngọt ít đường, các loại hạt hạnh nhân, sữa chua."
            )
        }
    }
}

