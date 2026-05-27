package com.example.data.repository

import com.example.data.local.PhoneDao
import com.example.data.models.PhoneEntity
import com.example.data.models.UserReviewEntity
import kotlinx.coroutines.flow.Flow

class PhoneRepository(private val phoneDao: PhoneDao) {

    val allPhones: Flow<List<PhoneEntity>> = phoneDao.getAllPhones()

    fun getPhoneById(id: Long): Flow<PhoneEntity?> {
        return phoneDao.getPhoneById(id)
    }

    fun getReviewsForPhone(phoneId: Long): Flow<List<UserReviewEntity>> {
        return phoneDao.getReviewsForPhone(phoneId)
    }

    fun getAverageRating(phoneId: Long): Flow<Float?> {
        return phoneDao.getAverageRatingForPhone(phoneId)
    }

    suspend fun insertPhone(phone: PhoneEntity): Long {
        return phoneDao.insertPhone(phone)
    }

    suspend fun insertReview(review: UserReviewEntity): Long {
        return phoneDao.insertReview(review)
    }

    suspend fun deletePhone(phoneId: Long) {
        phoneDao.deletePhoneById(phoneId)
    }

    suspend fun deleteReview(reviewId: Long) {
        phoneDao.deleteReviewById(reviewId)
    }

    suspend fun checkAndSeedData() {
        if (phoneDao.getPhonesCount() == 0) {
            // Seed Phones
            val iphoneId = phoneDao.insertPhone(
                PhoneEntity(
                    name = "iPhone 15 Pro Max",
                    brand = "Apple",
                    releaseDate = "September 2023",
                    priceRange = "$1,199 - $1,599",
                    imageUrl = "https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=500&auto=format&fit=crop&q=60",
                    cpuName = "Apple A17 Pro (3nm)",
                    cpuSingleCore = 2910,
                    cpuMultiCore = 7240,
                    gpuGflops = 2150,
                    antutuScore = 1645000,
                    photoDxoMarkScore = 154,
                    photoNoiseLevel = 92,
                    photoDynamicRange = 94,
                    photoLowLight = 91,
                    photoColorAccuracy = 95,
                    cameraSpecs = "48MP Main f/1.78, 12MP Periscope 5x, 12MP Ultra-wide f/2.2",
                    displaySpecs = "6.7\" Super Retina XDR OLED, 120Hz ProMotion, 2000 nits peak",
                    batterySpecs = "4441 mAh battery, 25W wired, 15W MagSafe charging",
                    weightGrams = 221,
                    osVersion = "iOS 17 (Upgradable to iOS 18)"
                )
            )

            val s24UltraId = phoneDao.insertPhone(
                PhoneEntity(
                    name = "Galaxy S24 Ultra",
                    brand = "Samsung",
                    releaseDate = "January 2024",
                    priceRange = "$1,299 - $1,619",
                    imageUrl = "https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=500&auto=format&fit=crop&q=60",
                    cpuName = "Snapdragon 8 Gen 3 for Galaxy (4nm)",
                    cpuSingleCore = 2310,
                    cpuMultiCore = 7260,
                    gpuGflops = 2400,
                    antutuScore = 1948000,
                    photoDxoMarkScore = 144,
                    photoNoiseLevel = 88,
                    photoDynamicRange = 92,
                    photoLowLight = 85,
                    photoColorAccuracy = 90,
                    cameraSpecs = "200MP Main f/1.7, 50MP Periscope 5x, 10MP Telephoto 3x, 12MP Ultra-wide",
                    displaySpecs = "6.8\" Dynamic AMOLED 2X, QHD+, 120Hz, Gorilla Armor glass (anti-reflective)",
                    batterySpecs = "5000 mAh battery, 45W wired, 15W wireless, reverse wireless charging",
                    weightGrams = 232,
                    osVersion = "Android 14 (One UI 6.1, 7 years updates)"
                )
            )

            val pixel8ProId = phoneDao.insertPhone(
                PhoneEntity(
                    name = "Pixel 8 Pro",
                    brand = "Google",
                    releaseDate = "October 2023",
                    priceRange = "$999 - $1,219",
                    imageUrl = "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=500&auto=format&fit=crop&q=60",
                    cpuName = "Google Tensor G3 (4nm)",
                    cpuSingleCore = 1765,
                    cpuMultiCore = 4450,
                    gpuGflops = 1250,
                    antutuScore = 1115000,
                    photoDxoMarkScore = 153,
                    photoNoiseLevel = 90,
                    photoDynamicRange = 97,
                    photoLowLight = 92,
                    photoColorAccuracy = 96,
                    cameraSpecs = "50MP Main f/1.68, 48MP Telephoto 5x f/2.8, 48MP Ultra-wide f/1.95",
                    displaySpecs = "6.7\" Super Actua LTPO OLED, 120Hz, 2400 nits peak, Gorilla Glass Victus 2",
                    batterySpecs = "5050 mAh battery, 30W wired, 23W wireless charging",
                    weightGrams = 213,
                    osVersion = "Android 14 (Pure Pixel Experience, 7 years updates)"
                )
            )

            val oneplus12Id = phoneDao.insertPhone(
                PhoneEntity(
                    name = "OnePlus 12",
                    brand = "OnePlus",
                    releaseDate = "December 2023",
                    priceRange = "$799 - $899",
                    imageUrl = "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=500&auto=format&fit=crop&q=60",
                    cpuName = "Snapdragon 8 Gen 3 (4nm)",
                    cpuSingleCore = 2210,
                    cpuMultiCore = 7085,
                    gpuGflops = 2300,
                    antutuScore = 1810000,
                    photoDxoMarkScore = 138,
                    photoNoiseLevel = 84,
                    photoDynamicRange = 88,
                    photoLowLight = 82,
                    photoColorAccuracy = 88,
                    cameraSpecs = "50MP Main f/1.6, 64MP Periscope 3x f/2.6, 48MP Ultra-wide f/2.2",
                    displaySpecs = "6.82\" LTPO AMOLED, 120Hz, 4500 nits peak, Dolby Vision, HDR10+",
                    batterySpecs = "5400 mAh battery, 100W SuperVOOC wired, 50W AIRVOOC wireless",
                    weightGrams = 220,
                    osVersion = "Android 14 (OxygenOS 14)"
                )
            )

            val xperiaId = phoneDao.insertPhone(
                PhoneEntity(
                    name = "Xperia 1 VI",
                    brand = "Sony",
                    releaseDate = "May 2024",
                    priceRange = "$1,299 - $1,399",
                    imageUrl = "https://images.unsplash.com/photo-1565630916779-e303be97b6f5?w=500&auto=format&fit=crop&q=60",
                    cpuName = "Snapdragon 8 Gen 3 (4nm)",
                    cpuSingleCore = 2185,
                    cpuMultiCore = 6910,
                    gpuGflops = 2300,
                    antutuScore = 1795000,
                    photoDxoMarkScore = 140,
                    photoNoiseLevel = 86,
                    photoDynamicRange = 87,
                    photoLowLight = 83,
                    photoColorAccuracy = 92,
                    cameraSpecs = "48MP Main f/1.9, 12MP Continuous Zoom Telephoto f/2.3-f/3.5, 12MP Ultra-wide",
                    displaySpecs = "6.5\" FHD+ LTPO OLED, 1-120Hz, 19.5:9 ratio, Bravia engine calibration",
                    batterySpecs = "5000 mAh battery, 30W wired, wireless charging, 2-day battery claim",
                    weightGrams = 192,
                    osVersion = "Android 14 (Minimal Xperia Launcher)"
                )
            )

            // Seed Reviews for iPhone 15 Pro Max
            phoneDao.insertReview(
                UserReviewEntity(
                    phoneId = iphoneId,
                    userName = "Marc Bennett",
                    rating = 5,
                    reviewText = "Insanely smooth frame rates in triple-A games. The Apple GPU with Ray Tracing is a console-level step forward! Noise levels in snaps are basically non-existent.",
                    cpuFeedback = "A17 Pro is an absolute powerhouse. Ray tracing runs incredibly fast in Resident Evil, though the titanium back gets warm.",
                    cameraFeedback = "5x optical camera produces sharp images. Photo Dynamic Range handles bright sunshine easily. Best videography device."
                )
            )
            phoneDao.insertReview(
                UserReviewEntity(
                    phoneId = iphoneId,
                    userName = "Lisa Chen",
                    rating = 4,
                    reviewText = "Very robust battery life and premium design. The camera captures colors beautifully, though occasionally indoor shots have a slightly warm tint.",
                    cpuFeedback = "Super responsive, zero stuttering when loading massive spreadsheets or multitasking.",
                    cameraFeedback = "Amazing HDR capabilities in high-contrast outdoor settings, though low-light details can sometimes feel AI-sharpened."
                )
            )

            // Seed Reviews for Galaxy S24 Ultra
            phoneDao.insertReview(
                UserReviewEntity(
                    phoneId = s24UltraId,
                    userName = "David K.",
                    rating = 5,
                    reviewText = "The anti-reflective glass screen is a game changer! Photos at 5x and 10x are extremely crisp. Snapdragon 8 Gen 3 handles emulators like a breeze.",
                    cpuFeedback = "Unmatched gaming stamina with the custom Galaxy cooling chamber. Stable frame rates, never thermal throttles.",
                    cameraFeedback = "200MP sensor captures breathtaking details. Dynamic range is outstanding; low-light is noticeably improved over S23."
                )
            )
            phoneDao.insertReview(
                UserReviewEntity(
                    phoneId = s24UltraId,
                    userName = "Sophia Martinez",
                    rating = 4,
                    reviewText = "Brilliant design, S-Pen is very useful. Photographically, it sometimes over-sharpens tree leaves, but overall photo scores are superb.",
                    cpuFeedback = "Insanely fast. Multi-tasking with split windows has absolutely no delays.",
                    cameraFeedback = "Zoom capability is unparalleled. Nightography is powerful, but dynamic indoor lighting can sometimes cause highlight blowout."
                )
            )

            // Seed Reviews for Pixel 8 Pro
            phoneDao.insertReview(
                UserReviewEntity(
                    phoneId = pixel8ProId,
                    userName = "Jonny Watts",
                    rating = 5,
                    reviewText = "Nothing beats the Google HDR algorithm. Dynamic Range is an absolute 10/10, skin tones are accurate and beautiful. True to life rendering.",
                    cpuFeedback = "Tensor G3 handles daily tasks and UI fluids with grace. It isn't a gaming benchmark champion but is optimized for on-device AI.",
                    cameraFeedback = "The best general point-and-shoot camera on the market. Low light portraits feel magical with minimal shutter lag."
                )
            )
            phoneDao.insertReview(
                UserReviewEntity(
                    phoneId = pixel8ProId,
                    userName = "Amara Sterling",
                    rating = 4,
                    reviewText = "Fantastic software and the screen brightness is intense. A little concerned that the CPU runs hot when taking continuous 4K videos.",
                    cpuFeedback = "Very capable Google Assistant features, but 3D rendering gets warm and throttles quicker than Snapdragon competitors.",
                    cameraFeedback = "Awesome macro focus and night sight. Continuous recording does heat up the sensor though."
                )
            )

            // Seed Reviews for OnePlus 12
            phoneDao.insertReview(
                UserReviewEntity(
                    phoneId = oneplus12Id,
                    userName = "Rajesh G.",
                    rating = 5,
                    reviewText = "This represents the absolute best value flagship of the year! Charging from 0 to 100% in 25 minutes is spectacular. Great camera partnership.",
                    cpuFeedback = "Runs Snapdragon 8 Gen 3 with dual cryo velocity cooling. It keeps cool and is incredibly snappy.",
                    cameraFeedback = "Hasselblad colors are rich and vibrant. Photo accuracy is top notch, though ultra-wide is a bit weaker than the main sensor."
                )
            )
        }
    }
}
