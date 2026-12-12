
package ph.edu.dlsu.kiosk

import ph.edu.dlsu.kiosk.model.account.AccountName
import ph.edu.dlsu.kiosk.model.account.Password
import ph.edu.dlsu.kiosk.model.account.permission.PermissionSet
import ph.edu.dlsu.kiosk.model.account.variant.AdminAccount
import ph.edu.dlsu.kiosk.model.common.Email
import ph.edu.dlsu.kiosk.model.common.Id
import ph.edu.dlsu.kiosk.model.common.Name
import ph.edu.dlsu.kiosk.model.eatery.Eatery
import ph.edu.dlsu.kiosk.model.eatery.PhoneNumber
import ph.edu.dlsu.kiosk.model.menu.MenuItem
import ph.edu.dlsu.kiosk.model.menu.Price
import java.nio.charset.StandardCharsets
import java.util.*

// -----------------------------------------------------------------------------
// DATA TRANSFER OBJECTS
// -----------------------------------------------------------------------------

data class EateryDao(
    val uuid: String,
    val name: String,
    val contactNumber: String,
    val location: String,
    val status: Eatery.Status = Eatery.Status.OPEN
)

data class AdminAccountDao(
    val uuid: String,
    val email: String,
    val firstName: String,
    val middleName: String? = null,
    val lastName: String,
    val password: String
)

data class WorkerAccountDao(
    val uuid: String,
    val eateryUuid: String,
    val firstName: String,
    val middleName: String? = null,
    val lastName: String,
    val password: String
)

data class MenuItemDao(
    val uuid: String,
    val eateryUuid: String,
    val name: String,
    val priceCentavos: Long,
    val status: MenuItem.Status = MenuItem.Status.AVAILABLE
)

// -----------------------------------------------------------------------------
// SEED DATA
// -----------------------------------------------------------------------------

val eateries = listOf(
    EateryDao(
        "belgian_waffles",
        "Belgian Waffles",
        "09170000001",
        "University Hall"
    ),
    EateryDao(
        "cordog_corner",
        "Cordog Corner",
        "09170000002",
        "DLSU Laguna"
    ),
    EateryDao(
        "kitchen_city",
        "Kitchen City",
        "09170000003",
        "DLSU Laguna"
    ),
    EateryDao(
        "dorms_cafe",
        "Dorm's Cafe",
        "09170000004",
        "DLSU Laguna"
    ),
    EateryDao(
        "shs_canteen",
        "SHS Canteen",
        "09170000005",
        "DLSU Laguna"
    ),
    EateryDao(
        "big_boyz",
        "Big Boyz",
        "09170000006",
        "DLSU Laguna"
    ),
    EateryDao(
        "ate_ricas_bacsilog",
        "Ate Rica's Bacsilog",
        "09170000007",
        "DLSU Laguna"
    )
)

val adminAccounts = listOf(
    AdminAccountDao(
        "andrei_sumilang",
        "andrei_sumilang@dlsu.edu.ph",
        "Andrei John", "Paleracio", "Sumilang",
        "andrei_sumilang"
    ),
    AdminAccountDao(
        "gyan_andrei",
        "gyan_andrei@dlsu.edu.ph",
        "Gyan Andrei", "Navea", "Catabay",
        "gyan_catabay"
    ),
    AdminAccountDao(
        "fatima_orolfo",
        "fatima_orolfo@dlsu.edu.ph",
        "Fatima", null, "Orolfo",
        "ayesa_tesorero"
    ),
    AdminAccountDao(
        "ayesa_tesorero",
        "ayesa_tesorero@dlsu.edu.ph",
        "Ayesa", null, "Tesorero",
        "ayesa_tesorero"
    )
)

val workerFirstNames = listOf(
    "Adrian", "Alex", "Angela", "Ashley", "Beatrice",
    "Bianca", "Carlos", "Christian", "Daniel", "David",
    "Elaine", "Ella", "Gabriel", "Hannah", "Isabella",
    "Jacob", "James", "Joshua", "Julia", "Katherine",
    "Kyle", "Lance", "Lucas", "Mark", "Matthew",
    "Miguel", "Nathan", "Nicole", "Patricia", "Paolo",
    "Rafael", "Sean", "Sophia", "Therese", "Tristan"
)

val workerLastNames = listOf(
    "Aquino", "Bautista", "Castillo", "Cruz", "Dela Cruz",
    "Garcia", "Gonzales", "Lim", "Lopez", "Mendoza",
    "Navarro", "Reyes", "Rivera", "Santos", "Torres",
    "Villanueva"
)

val workerAccounts: List<WorkerAccountDao> =
    eateries.flatMap { eatery ->
        val random = kotlin.random.Random(eatery.uuid.hashCode())
        val workerCount = random.nextInt(2, 6)

        (1..workerCount).map { index ->
            val uuid = "${eatery.uuid}_worker_$index"

            WorkerAccountDao(
                uuid = uuid,
                eateryUuid = eatery.uuid,
                firstName = workerFirstNames.random(random),
                lastName = workerLastNames.random(random),
                password = uuid
            )
        }
    }

val menuItems = listOf(
    // Belgian Waffles
    MenuItemDao("bw_plain", "belgian_waffles", "Plain Waffle", 4600),
    MenuItemDao("bw_chocolate", "belgian_waffles", "Chocolate Waffle", 6300),
    MenuItemDao("bw_caramel", "belgian_waffles", "Caramel Waffle", 6300),
    MenuItemDao("bw_peanut_butter", "belgian_waffles", "Peanut Butter Waffle", 6300),
    MenuItemDao("bw_strawberry", "belgian_waffles", "Strawberry Waffle", 6800),
    MenuItemDao("bw_blueberry", "belgian_waffles", "Blueberry Waffle", 6800),
    MenuItemDao("bw_custard", "belgian_waffles", "Custard Waffle", 6800),
    MenuItemDao("bw_hazelnut", "belgian_waffles", "Hazelnut Waffle", 7400),
    MenuItemDao("bw_cream_cheese", "belgian_waffles", "Cream Cheese Waffle", 7400),
    MenuItemDao("bw_banana_chocolate", "belgian_waffles", "Banana Chocolate Waffle", 7400),
    MenuItemDao("bw_banana_caramel", "belgian_waffles", "Banana Caramel Waffle", 7400),
    MenuItemDao("bw_cookies_cream", "belgian_waffles", "Cookies & Cream Waffle", 8000),
    MenuItemDao("bw_egg_cheddar", "belgian_waffles", "Scrambled Egg Cheddar Waffle", 8000),
    MenuItemDao("bw_tuna_garlic", "belgian_waffles", "Tuna Garlic Cream Cheese Waffle", 8600),

    // Ate Rica's Bacsilog
    MenuItemDao("ar_bacsilog", "ate_ricas_bacsilog", "Bacsilog", 7900),
    MenuItemDao("ar_hotsilog", "ate_ricas_bacsilog", "Hotsilog", 7900),
    MenuItemDao("ar_footsilog", "ate_ricas_bacsilog", "Footsilog", 7900),
    MenuItemDao("ar_tapsilog", "ate_ricas_bacsilog", "Tapsilog", 9900),
    MenuItemDao("ar_tocilog", "ate_ricas_bacsilog", "Tocilog", 9900),
    MenuItemDao("ar_nuggetsilog", "ate_ricas_bacsilog", "Nuggetsilog", 9900),
    MenuItemDao("ar_bagnetsisig", "ate_ricas_bacsilog", "Bagnet Sisig", 9900)
)

// -----------------------------------------------------------------------------
// UTILITIES
// -----------------------------------------------------------------------------

fun generateUuid(seed: String): UUID =
    UUID.nameUUIDFromBytes(seed.toByteArray(StandardCharsets.UTF_8))

fun sql(value: String): String =
    "'${value.replace("'", "''")}'"

// -----------------------------------------------------------------------------
// EATERY DML
// -----------------------------------------------------------------------------

fun generateEateryDml(): List<String> =
    eateries.map { dao ->
        val eatery = Eatery(
            Id(generateUuid(dao.uuid)),
            Name.of(dao.name).value,
            Email.of("${dao.uuid}@gmail.com").value,
            dao.status,
            PhoneNumber.of(dao.contactNumber).value,
            Name.of(dao.location).value
        )

        """
            INSERT INTO Eatery (
                id,
                name,
                email,
                contact_number,
                status,
                location
            ) VALUES (
                ${sql(eatery.id.value.toString())},
                ${sql(eatery.name.value)},
                ${sql(eatery.email.value)},
                ${sql(eatery.phoneNumber.value)},
                ${sql(eatery.status.name)},
                ${sql(eatery.location.value)}
            );
        """.trimIndent()
    }

// -----------------------------------------------------------------------------
// ACCOUNT DML
// -----------------------------------------------------------------------------

fun generateAccountDml(): List<String> =
    adminAccounts.map { dao ->
        val account = AdminAccount(
            Id(generateUuid(dao.uuid)),
            AccountName.of(
                dao.firstName,
                dao.middleName,
                dao.lastName
            ).value,
            Email.of(dao.email).value,
            Password.ofRaw(dao.password).value,
            PermissionSet.empty()
        )

        """
            INSERT INTO Account (
                id,
                eatery_id,
                first_name,
                middle_name,
                last_name,
                email,
                password,
                permission
            ) VALUES (
                ${sql(account.id.value.toString())},
                NULL,
                ${sql(account.name.firstName.value)},
                ${account.name.middleName?.let { sql(it.value) } ?: "NULL"},
                ${sql(account.name.lastName.value)},
                ${sql(account.email.value)},
                ${sql(account.password.value)},
                ${account.permissions.mask}
            );
        """.trimIndent()
    }

// -----------------------------------------------------------------------------
// MENU ITEM DML
// -----------------------------------------------------------------------------

fun generateMenuItemDml(): List<String> =
    menuItems.map { dao ->
        val item = MenuItem(
            Id(generateUuid(dao.uuid)),
            Id(generateUuid(dao.eateryUuid)),
            Name.of(dao.name).value,
            Price.ofCentavos(dao.priceCentavos).value,
            dao.status
        )

        """
            INSERT INTO MenuItem (
                id,
                eatery_id,
                name,
                price,
                status,
                is_deleted
            ) VALUES (
                ${sql(item.id.value.toString())},
                ${sql(item.eateryId.value.toString())},
                ${sql(item.name.value)},
                ${item.price.centavos},
                ${sql(item.status.name)},
                FALSE
            );
        """.trimIndent()
    }

fun generateWorkerAccountDml(): List<String> =
    workerAccounts.map { dao ->
        val name = AccountName.of(
            dao.firstName,
            dao.middleName,
            dao.lastName
        ).value

        val email = Email.of("${dao.uuid}@gmail.com").value
        val password = Password.ofRaw(dao.password).value

        """
            INSERT INTO Account (
                id,
                eatery_id,
                first_name,
                middle_name,
                last_name,
                email,
                password,
                permission
            ) VALUES (
                ${sql(generateUuid(dao.uuid).toString())},
                ${sql(generateUuid(dao.eateryUuid).toString())},
                ${sql(name.firstName.value)},
                ${name.middleName?.let { sql(it.value) } ?: "NULL"},
                ${sql(name.lastName.value)},
                ${sql(email.value)},
                ${sql(password.value)},
                0
            );
        """.trimIndent()
    }

// -----------------------------------------------------------------------------
// ENTRY POINT
// -----------------------------------------------------------------------------

fun main() {
    println("-- EATERIES")
    generateEateryDml().forEach(::println)

    println("\n-- ADMIN ACCOUNTS")
    generateAccountDml().forEach(::println)

    println("\n-- EATERY ACCOUNTS")
    generateAccountDml().forEach(::println)

    println("\n-- MENU ITEMS")
    generateMenuItemDml().forEach(::println)
}
