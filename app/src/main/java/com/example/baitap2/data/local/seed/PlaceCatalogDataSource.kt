package com.example.baitap2.data.local.seed

import com.example.baitap2.R
import com.example.baitap2.domain.model.Place
import com.example.baitap2.domain.model.Region
import com.example.baitap2.domain.model.Review
import com.example.baitap2.domain.model.ServiceOffering

/**
 * Nguồn dữ liệu danh mục 6 danh lam thắng cảnh tiêu biểu 3 miền Bắc - Trung - Nam,
 * kèm bảng giá dịch vụ tham khảo và dữ liệu đánh giá mẫu ban đầu.
 */
object PlaceCatalogDataSource {

    val catalogPlaces: List<Place> = listOf(
        Place(
            id = "1",
            name = "Vịnh Hạ Long",
            region = Region.NORTH,
            address = "TP. Hạ Long, Quảng Ninh",
            baseRating = 4.9f,
            bestSeason = "Tháng 4 – Tháng 10",
            description = "Di sản thiên nhiên thế giới được UNESCO công nhận với gần 2.000 hòn đảo đá vôi kỳ vĩ nhô lên giữa làn nước ngọc bích.",
            imageResId = R.drawable.halong,
            services = listOf(
                ServiceOffering("Vé du thuyền tham quan vịnh (6 tiếng)", 650_000L, "khách"),
                ServiceOffering("Trải nghiệm chèo Kayak Hang Luồn", 150_000L, "thuyền"),
                ServiceOffering("Phòng khách sạn 4 sao view vịnh", 1_350_000L, "đêm"),
                ServiceOffering("Tour du thuyền nghỉ đêm 2N1Đ trọn gói", 2_650_000L, "khách")
            ),
            itinerary = listOf(
                "Sáng: Đến cảng quốc tế Tuần Châu, làm thủ tục lên du thuyền ngắm toàn cảnh Vịnh Hạ Long.",
                "Trưa: Thưởng thức hải sản tươi sống trên tàu, check-in biểu tượng Hòn Trống Mái (Gà Chọi).",
                "Chiều: Chèo thuyền Kayak xuyên Hang Luồn và khám phá nhũ đá huyền ảo tại Động Thiên Cung.",
                "Tối: Trở về bờ, dạo phố cổ Bãi Cháy, ngắm cầu Bãi Cháy lên đèn và thưởng thức chả mực giã tay."
            ),
            tips = listOf(
                "Thời điểm đẹp nhất là từ tháng 4 đến tháng 10 với nắng đẹp và biển êm.",
                "Chuẩn bị kem chống nắng, kính râm, mũ rộng vành và túi chống nước cho điện thoại.",
                "Nên đặt vé du thuyền trước ít nhất 3 - 5 ngày nếu khởi hành dịp cuối tuần."
            )
        ),
        Place(
            id = "2",
            name = "Tràng An - Ninh Bình",
            region = Region.NORTH,
            address = "Hoa Lư, Ninh Bình",
            baseRating = 4.8f,
            bestSeason = "Tháng 1 – Tháng 6",
            description = "Quần thể di sản thế giới kép văn hóa và thiên nhiên duy nhất tại Đông Nam Á với hệ thống hang động xuyên thủy và núi đá vôi trùng điệp.",
            imageResId = R.drawable.trangan,
            services = listOf(
                ServiceOffering("Vé thuyền đò Tràng An (Tuyến 1/2/3)", 250_000L, "khách"),
                ServiceOffering("Vé tham quan & săn mây Đỉnh Hang Múa", 100_000L, "khách"),
                ServiceOffering("Thuê xe máy khám phá Cố đô cả ngày", 150_000L, "xe"),
                ServiceOffering("Homestay sinh thái ven đầm sen", 780_000L, "đêm")
            ),
            itinerary = listOf(
                "Sáng: Xuống bến thuyền Tràng An, chọn tuyến số 2 hoặc tuyến số 3 xuyên qua các hang nước dài nhất.",
                "Trưa: Thưởng thức đặc sản thịt dê núi tương bần và cơm cháy sốt dê Ninh Bình.",
                "Chiều: Chinh phục 486 bậc đá núi Ngọa Long (Hang Múa) ngắm trọn dòng sông Ngô Đồng từ trên cao.",
                "Tối: Tản bộ tại Phố cổ Hoa Lư, ngắm tháp Tứ Ân lung linh soi bóng mặt hồ Kỳ Lân."
            ),
            tips = listOf(
                "Hành trình ngồi đò kéo dài 2.5 – 3 giờ, nên mang theo nón lá hoặc ô che nắng nhẹ.",
                "Chọn trang phục lịch sự, kín đáo khi ghé thăm các đền đài tâm linh trên tuyến thuyền.",
                "Mang giày thể thao đế bám tốt khi leo các bậc đá tự nhiên tại Hang Múa."
            )
        ),
        Place(
            id = "3",
            name = "Phố cổ Hội An",
            region = Region.CENTRAL,
            address = "TP. Hội An, Quảng Nam",
            baseRating = 4.9f,
            bestSeason = "Tháng 2 – Tháng 7",
            description = "Thương cảng cổ kính bên dòng sông Hoài với những dãy nhà tường vàng mái ngói rêu phong và hàng ngàn chiếc đèn lồng rực rỡ về đêm.",
            imageResId = R.drawable.hoian,
            services = listOf(
                ServiceOffering("Đi thuyền sông Hoài & thả đèn hoa đăng", 170_000L, "thuyền"),
                ServiceOffering("Vé xem thực cảnh Show Ký Ức Hội An", 600_000L, "khách"),
                ServiceOffering("Workshop tự tay làm đèn lồng truyền thống", 250_000L, "khách"),
                ServiceOffering("Thuê xe đạp dạo phố cổ & làng rau Trà Quế", 60_000L, "ngày")
            ),
            itinerary = listOf(
                "Sáng: Thưởng thức tô Cao lầu nóng hổi, bách bộ qua Chùa Cầu và nhà cổ Tấn Ký hơn 200 năm tuổi.",
                "Trưa: Thưởng thức bánh mì Phượng, cơm gà Bà Buội và nước Mót thảo mộc thanh mát.",
                "Chiều: Đạp xe ra biển An Bàng hoặc nhâm nhi cà phê tầng thượng ngắm toàn cảnh mái ngói cổ.",
                "Tối: Ngồi ghe gỗ thả đèn hoa đăng trên sông Hoài, nghe bài chòi dân gian."
            ),
            tips = listOf(
                "Mùa khô từ tháng 2 đến tháng 7 thời tiết nắng dịu, rất lý tưởng để chụp ảnh ngoài trời.",
                "Đêm 14 âm lịch hàng tháng phố cổ tắt đèn điện, chỉ thắp nến và đèn lồng vô cùng huyền ảo.",
                "Khung giờ 6h00 – 8h00 sáng là lúc phố cổ yên bình và vắng du khách nhất."
            )
        ),
        Place(
            id = "4",
            name = "Đà Nẵng & Cầu Vàng",
            region = Region.CENTRAL,
            address = "Hòa Vang & Sơn Trà, Đà Nẵng",
            baseRating = 4.8f,
            bestSeason = "Tháng 3 – Tháng 8",
            description = "Thành phố biển năng động và đáng sống bậc nhất Việt Nam, kết nối bãi biển Mỹ Khê quyến rũ với đỉnh Bà Nà Hills và Cầu Vàng độc đáo.",
            imageResId = R.drawable.danang,
            services = listOf(
                ServiceOffering("Vé cáp treo khứ hồi Sun World Bà Nà Hills", 900_000L, "khách"),
                ServiceOffering("Combo Cáp treo + Buffet trưa Làng Pháp", 1_250_000L, "khách"),
                ServiceOffering("Khách sạn view trực diện biển Mỹ Khê", 1_100_000L, "đêm"),
                ServiceOffering("Thuê ô tô du lịch tự lái 4 chỗ theo ngày", 850_000L, "ngày")
            ),
            itinerary = listOf(
                "Sáng: Khởi hành đi tuyến cáp treo đạt kỷ lục thế giới lên Bà Nà Hills, check-in Cầu Vàng giữa biển mây.",
                "Trưa: Thưởng thức đại tiệc buffet Á - Âu tại khu Làng Pháp cổ kính và vui chơi Fantasy Park.",
                "Chiều: Về lại trung tâm tắm biển Mỹ Khê và dạo cung đường bán đảo Sơn Trà - Chùa Linh Ứng.",
                "Tối: Xem Cầu Rồng phun lửa & phun nước lúc 21h00 (Thứ 6, Thứ 7, Chủ nhật) và khám phá chợ đêm Sơn Trà."
            ),
            tips = listOf(
                "Nên đi chuyến cáp treo đầu tiên lúc 7h30 – 8h00 sáng để chụp Cầu Vàng thông thoáng nhất.",
                "Mang theo áo khoác mỏng vì nhiệt độ trên đỉnh Bà Nà thường thấp hơn dưới phố 6 – 8°C.",
                "Khi ăn hải sản nên chọn các nhà hàng niêm yết giá rõ ràng dọc đường Võ Nguyên Giáp."
            )
        ),
        Place(
            id = "5",
            name = "Đảo Ngọc Phú Quốc",
            region = Region.SOUTH,
            address = "TP. Phú Quốc, Kiên Giang",
            baseRating = 4.9f,
            bestSeason = "Tháng 11 – Tháng 4",
            description = "Thiên đường biển đảo nhiệt đới phương Nam với bãi cát trắng mịn như kem, rạn san hô rực rỡ và hoàng hôn đẹp bậc nhất Việt Nam.",
            imageResId = R.drawable.phuquoc,
            services = listOf(
                ServiceOffering("Tour cano 4 đảo Nam Phú Quốc & lặn san hô", 750_000L, "khách"),
                ServiceOffering("Vé cáp treo vượt biển Hòn Thơm 3 dây", 650_000L, "khách"),
                ServiceOffering("Combo VinWonders & Vinpearl Safari", 1_350_000L, "khách"),
                ServiceOffering("Resort nghỉ dưỡng sát biển Bãi Trường", 1_850_000L, "đêm")
            ),
            itinerary = listOf(
                "Sáng: Lên cano cao tốc khám phá quần đảo An Thới (Hòn Mây Rút, Hòn Móng Tay, Hòn Gầm Ghì).",
                "Trưa: Dùng bữa hải sản tươi rói trên đảo và nghỉ ngơi dưới hàng dừa xanh mát.",
                "Chiều: Lặn ngắm san hô tự nhiên và trải nghiệm tuyến cáp treo vượt biển Hòn Thơm dài gần 8 km.",
                "Tối: Ngắm hoàng hôn tại Thị trấn Hoàng Hôn (Sunset Town) và thưởng thức ẩm thực chợ đêm Dương Đông."
            ),
            tips = listOf(
                "Mùa khô từ tháng 11 đến tháng 4 năm sau biển lặng, nước trong vắt nhìn thấu đáy.",
                "Nhất định phải thử Bún quậy Kiến Xây, gỏi cá trích cuốn bánh tráng và nhum biển nướng mỡ hành.",
                "Mua nước mắm cốt và hồ tiêu Phú Quốc tại nhà thùng truyền thống có hỗ trợ đóng gói ký gửi."
            )
        ),
        Place(
            id = "6",
            name = "Chợ nổi Cái Răng",
            region = Region.SOUTH,
            address = "Quận Cái Răng, TP. Cần Thơ",
            baseRating = 4.7f,
            bestSeason = "Quanh năm (Đẹp nhất Tháng 5 – Tháng 8)",
            description = "Di sản văn hóa phi vật thể quốc gia tái hiện nhịp sống giao thương sông nước hào sảng của miền Tây Nam Bộ ngay từ lúc bình minh.",
            imageResId = R.drawable.cairang,
            services = listOf(
                ServiceOffering("Thuê ghe/tàu riêng tham quan chợ nổi sớm", 450_000L, "chuyến"),
                ServiceOffering("Tour chợ nổi + lò hủ tiếu + miệt vườn trái cây", 390_000L, "khách"),
                ServiceOffering("Trải nghiệm điểm tâm hủ tiếu & cà phê kho trên ghe", 75_000L, "combo"),
                ServiceOffering("Vé ăn tối du thuyền sông Hậu nghe đờn ca tài tử", 420_000L, "khách")
            ),
            itinerary = listOf(
                "05h00: Xuất phát từ bến Ninh Kiều xuôi dòng sông Cần Thơ đón bình minh trên chợ nổi Cái Răng.",
                "06h30: Thưởng thức tô hủ tiếu nóng hổi và ly cà phê sữa đá được chế biến ngay trên ghe bồng bềnh.",
                "09h30: Ghé thăm lò làm hủ tiếu truyền thống và thưởng thức trái cây tươi tại vườn sinh thái Phong Điền.",
                "19h00: Dạo cầu đi bộ Ninh Kiều và lên du thuyền sông Hậu nghe đờn ca tài tử Nam Bộ."
            ),
            tips = listOf(
                "Nên khởi hành từ 5h00 – 5h30 sáng vì chợ nổi họp nhộn nhịp nhất khi mặt trời vừa ló dạng.",
                "Quan sát cây 'bẹo' treo trước mũi ghe để biết chủ ghe đang bán nông sản gì — nét văn hóa độc nhất miền Tây.",
                "Chuẩn bị tiền mặt mệnh giá nhỏ và mặc áo phao đầy đủ suốt hành trình trên sông."
            )
        )
    )

    fun initialSampleReviews(nowEpochMillis: Long = System.currentTimeMillis()): List<Review> {
        val dayMillis = 86_400_000L
        return listOf(
            Review(
                id = "seed-rev-1",
                placeId = "1",
                author = "Nguyễn Minh Anh",
                rating = 5,
                comment = "Du thuyền sạch đẹp, chèo Kayak ở Hang Luồn nước xanh ngọc cực kỳ ấn tượng!",
                createdAtEpochMillis = nowEpochMillis - 5 * dayMillis
            ),
            Review(
                id = "seed-rev-2",
                placeId = "2",
                author = "Trần Hoàng Nam",
                rating = 5,
                comment = "Tuyến đò số 3 yên tĩnh, cô lái đò nhiệt tình kể chuyện lịch sử Cố đô rất hay.",
                createdAtEpochMillis = nowEpochMillis - 4 * dayMillis
            ),
            Review(
                id = "seed-rev-3",
                placeId = "3",
                author = "Lê Thu Hà",
                rating = 5,
                comment = "Phố cổ buổi tối lên đèn lồng lung linh, thả hoa đăng trên sông Hoài rất đáng thử.",
                createdAtEpochMillis = nowEpochMillis - 3 * dayMillis
            ),
            Review(
                id = "seed-rev-4",
                placeId = "4",
                author = "Phạm Quốc Bảo",
                rating = 5,
                comment = "Đi cáp treo Bà Nà chuyến sớm chụp Cầu Vàng không bị đông, khí hậu mát lạnh dễ chịu.",
                createdAtEpochMillis = nowEpochMillis - 2 * dayMillis
            ),
            Review(
                id = "seed-rev-5",
                placeId = "5",
                author = "Võ Ngọc Trâm",
                rating = 5,
                comment = "Nước biển Nam đảo Phú Quốc trong vắt, lặn ngắm san hô và ngắm hoàng hôn tuyệt đẹp.",
                createdAtEpochMillis = nowEpochMillis - 1 * dayMillis
            ),
            Review(
                id = "seed-rev-6",
                placeId = "6",
                author = "Đặng Thanh Tùng",
                rating = 5,
                comment = "Ăn tô hủ tiếu nóng ngay trên ghe lúc 6h sáng giữa sông là trải nghiệm nhớ mãi!",
                createdAtEpochMillis = nowEpochMillis - 12 * 3_600_000L
            )
        )
    }
}
