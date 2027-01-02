package com.yeditepe.lostandfound.data

import com.yeditepe.lostandfound.R
import com.yeditepe.lostandfound.model.*

object SampleData {

    val categories = listOf(
        Category(id = "cat_elec", name = "Electronics"),
        Category(id = "cat_wallet", name = "Wallet & Card"),
        Category(id = "cat_keys", name = "Keys"),
        Category(id = "cat_acc", name = "Accessories"),
        Category(id = "cat_book", name = "Books & Notes"),
        Category(id = "cat_bag", name = "Bags")
    )

    val locations = listOf(
        Location(id = "loc_eng", name = "Faculty of Engineering"),
        Location(id = "loc_lib", name = "Central Library"),
        Location(id = "loc_law", name = "Faculty of Law"),
        Location(id = "loc_ikm", name = "Inonu Cultural Center"),
        Location(id = "loc_med", name = "Faculty of Medicine"),
        Location(id = "loc_arts", name = "Faculty of Arts & Sciences"),
        Location(id = "loc_fe", name = "Faculty of Economics"),
        Location(id = "loc_sport", name = "Sports Center"),
        Location(id = "loc_fine", name = "Fine Arts Building")
    )

    val items = listOf(
        Item(
            id = "item_1",
            title = "Black wireless headphones",
            description = "Found on the 3rd floor study table near the window. Comes without a charging cable.",
            status = ItemStatus.FOUND,
            category = categories[0],
            location = locations[0],
            imageUrls = emptyList(),
            imageResId = R.drawable.item_headphones,
            ownerName = "Can D.",
            ownerInitials = "CD",
            ownerEmail = "can.demir@std.yeditepe.edu.tr",
            ownerPhone = "+905321001010",
            postedAgo = "2h ago",
            replyCount = 2,
            createdAtEpochMs = 1735640000000L,
            handoverState = HandoverState.NONE,
            isJoinedByCurrentUser = false,
            comments = listOf(
                ForumComment("c1", "Deniz A.", "DA", false, "1h ago", "Are there any scratches on the left earcup?"),
                ForumComment("c2", "Can D.", "CD", true, "45m ago", "No, looks clean. I can check the serial if you share it.")
            )
        ),
        Item(
            id = "item_2",
            title = "Brown leather wallet",
            description = "Found near the photocopy machine on the ground floor. No ID card inside, only a few cards.",
            status = ItemStatus.FOUND,
            category = categories[1],
            location = locations[1],
            imageUrls = emptyList(),
            imageResId = R.drawable.item_wallet,
            ownerName = "Mert T.",
            ownerInitials = "MT",
            ownerEmail = "mert.turan@std.yeditepe.edu.tr",
            ownerPhone = "+905332002020",
            postedAgo = "4h ago",
            replyCount = 2,
            createdAtEpochMs = 1735630000000L,
            handoverState = HandoverState.NONE,
            isJoinedByCurrentUser = true,
            comments = listOf(
                ForumComment("c3", "Zeynep A. (You)", "ZA", false, "2h ago", "Could be mine, is there a purple library card inside?"),
                ForumComment("c4", "Mert T.", "MT", true, "1h ago", "Yes there is! What else is in the wallet?")
            )
        ),
        Item(
            id = "item_3",
            title = "Keychain with 3 keys",
            description = "Found on the bench in front of Amphitheater 2. Silver ring with three keys.",
            status = ItemStatus.DELIVERED,
            category = categories[2],
            location = locations[2],
            imageUrls = emptyList(),
            imageResId = R.drawable.item_keys,
            ownerName = "You",
            ownerInitials = "ZA",
            ownerEmail = "zeynep.akcora@std.yeditepe.edu.tr",
            isCurrentUserOwner = true,
            postedAgo = "Yesterday",
            replyCount = 1,
            createdAtEpochMs = 1735550000000L,
            handoverState = HandoverState.COMPLETED,
            handoverCounterpartName = "Mert",
            comments = listOf(
                ForumComment("c5", "Mert T.", "MT", false, "Yesterday", "These are mine! One house key, one bike lock, one locker key.")
            )
        ),
        Item(
            id = "item_4",
            title = "Red folding umbrella",
            description = "Left in the umbrella stand at the entrance of the concert hall.",
            status = ItemStatus.FOUND,
            category = categories[3],
            location = locations[3],
            imageUrls = emptyList(),
            imageResId = R.drawable.item_umbrella,
            ownerName = "Ece Y.",
            ownerInitials = "EY",
            ownerEmail = "ece.yilmaz@std.yeditepe.edu.tr",
            ownerPhone = "+905343003030",
            postedAgo = "Yesterday",
            replyCount = 2,
            createdAtEpochMs = 1735540000000L,
            handoverState = HandoverState.OTHER_PARTY_CONFIRMED,
            handoverCounterpartName = "Ece",
            isJoinedByCurrentUser = true,
            comments = listOf(
                ForumComment("c6", "Zeynep A. (You)", "ZA", false, "Yesterday", "Is there a small tag inside the sleeve?"),
                ForumComment("c7", "Ece Y.", "EY", true, "Yesterday", "Yes! I can hand it over in front of the library.")
            )
        ),
        Item(
            id = "item_6",
            title = "Black laptop charger",
            description = "Left plugged into an outlet in the computer lab. Standard black adapter.",
            status = ItemStatus.FOUND,
            category = categories[0],
            location = locations[0],
            imageUrls = emptyList(),
            imageResId = R.drawable.item_charger,
            ownerName = "You",
            ownerInitials = "ZA",
            ownerEmail = "zeynep.akcora@std.yeditepe.edu.tr",
            isCurrentUserOwner = true,
            postedAgo = "2d ago",
            replyCount = 2,
            createdAtEpochMs = 1735450000000L,
            handoverState = HandoverState.FINDER_CONFIRMED,
            handoverCounterpartName = "Deniz",
            comments = listOf(
                ForumComment("c8", "Deniz K.", "DK", false, "1d ago", "That's my 65W Lenovo adapter! Can we meet at Engineering?"),
                ForumComment("c9", "Zeynep A. (You)", "ZA", true, "1d ago", "Sure, see you at the ground floor lobby at 14:00.")
            )
        ),
        Item(
            id = "item_7",
            title = "Blue backpack with keyring",
            description = "Found on the 2nd floor hallway bench outside Classroom 204.",
            status = ItemStatus.FOUND,
            category = categories[5],
            location = locations[0],
            imageUrls = emptyList(),
            imageResId = null,
            ownerName = "You",
            ownerInitials = "ZA",
            ownerEmail = "zeynep.akcora@std.yeditepe.edu.tr",
            isCurrentUserOwner = true,
            postedAgo = "3h ago",
            replyCount = 1,
            createdAtEpochMs = 1735635000000L,
            handoverState = HandoverState.NONE,
            comments = listOf(
                ForumComment("c10", "Kerem S.", "KS", false, "1h ago", "I think that's mine — it has a yellow Yeditepe keychain on the front zipper.")
            )
        )
    )
}
