
package com.pm.rentalmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.pm.rentalmanager.data.*
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PMRentalApp()
        }
    }
}

class RentalViewModel(private val db: AppDatabase) :
    androidx.lifecycle.ViewModel() {

    val rentals = db.rentalDao().all()
    val inventory = db.inventoryDao().get()

    suspend fun add(r: Rental) {
        db.rentalDao().insert(r)
    }

    suspend fun returned(id: Long) {
        db.rentalDao().markReturned(id)
    }

    suspend fun saveInventory(v: Int, c: Int) {
        db.inventoryDao().save(Inventory(1, v, c))
    }
}

// FIX 1: Experimental Material 3 API
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PMRentalApp() {

    val context = LocalContext.current

    val vm = remember {
        RentalViewModel(AppDatabase.get(context))
    }

    val rentals by vm.rentals.collectAsState(initial = emptyList())

    // FIX 2: Handle nullable inventory safely
    val inv by vm.inventory.collectAsState(initial = null)

    val inventoryData = inv ?: Inventory(1, 0, 0)

    val scope = rememberCoroutineScope()

    var tab by remember {
        mutableStateOf(0)
    }

    MaterialTheme {

        Scaffold(

            topBar = {
                TopAppBar(
                    title = {
                        Text("PM Decoration & Rental")
                    }
                )
            },

            bottomBar = {
                NavigationBar {

                    listOf(
                        "Dashboard",
                        "New Rental",
                        "Rentals",
                        "Inventory"
                    ).forEachIndexed { i, name ->

                        NavigationBarItem(
                            selected = tab == i,
                            onClick = { tab = i },
                            icon = {},
                            label = { Text(name) }
                        )
                    }
                }
            }

        ) { padding ->

            Box(
                Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {

                when (tab) {

                    0 -> Dashboard(
                        rentals,
                        inventoryData
                    )

                    1 -> NewRental(
                        rentals,
                        inventoryData,
                        onSave = { rental ->
                            scope.launch {
                                vm.add(rental)
                                tab = 2
                            }
                        }
                    )

                    2 -> RentalList(
                        rentals,
                        onReturn = { id ->
                            scope.launch {
                                vm.returned(id)
                            }
                        }
                    )

                    3 -> InventoryScreen(
                        inventoryData,
                        onSave = { vessels, chairs ->
                            scope.launch {
                                vm.saveInventory(vessels, chairs)
                            }
                        }
                    )
                }
            }
        }
    }
}

// DASHBOARD
@Composable
fun Dashboard(
    rentals: List<Rental>,
    inv: Inventory
) {

    val active = rentals.filter {
        it.status == "ACTIVE"
    }

    val rentedVessels = active.sumOf {
        it.vesselQty
    }

    val rentedChairs = active.sumOf {
        it.chairQty
    }

    LazyColumn(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        item {
            Text(
                "Dashboard",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        item {
            Card {
                Column(Modifier.padding(18.dp)) {

                    Text("Vessels")
                    Text("Total: ${inv.totalVessels}")
                    Text("Available: ${inv.totalVessels - rentedVessels}")
                    Text("Rented: $rentedVessels")
                }
            }
        }

        item {
            Card {
                Column(Modifier.padding(18.dp)) {

                    Text("Chairs")
                    Text("Total: ${inv.totalChairs}")
                    Text("Available: ${inv.totalChairs - rentedChairs}")
                    Text("Rented: $rentedChairs")
                }
            }
        }

        item {
            Card {
                Column(Modifier.padding(18.dp)) {

                    Text("Active Rentals")

                    Text(
                        active.size.toString(),
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
            }
        }
    }
}

// NEW RENTAL
@Composable
fun NewRental(
    rentals: List<Rental>,
    inv: Inventory,
    onSave: (Rental) -> Unit
) {

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var start by remember { mutableStateOf(today()) }
    var days by remember { mutableStateOf("1") }
    var vessel by remember { mutableStateOf("0") }
    var chair by remember { mutableStateOf("0") }
    var error by remember { mutableStateOf("") }

    val active = rentals.filter {
        it.status == "ACTIVE"
    }

    val availableVessels =
        inv.totalVessels - active.sumOf { it.vesselQty }

    val availableChairs =
        inv.totalChairs - active.sumOf { it.chairQty }

    val returnDate = addDays(
        start,
        days.toIntOrNull() ?: 1
    )

    LazyColumn(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        item {
            Text(
                "New Rental",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        item {
            Field("Customer Name", name) {
                name = it
                error = ""
            }
        }

        item {
            Field("Phone Number", phone) {
                phone = it
            }
        }

        item {
            Field("Address", address) {
                address = it
            }
        }

        item {
            Field("Start Date (YYYY-MM-DD)", start) {
                start = it
                error = ""
            }
        }

        item {
            Field("Number of Days", days) {
                days = it
                error = ""
            }
        }

        item {
            Text("Available Vessels: $availableVessels")
        }

        item {
            Field("Number of Vessels", vessel) {
                vessel = it
                error = ""
            }
        }

        item {
            Text("Available Chairs: $availableChairs")
        }

        item {
            Field("Number of Chairs", chair) {
                chair = it
                error = ""
            }
        }

        item {
            Text("Return Date: $returnDate")
        }

        item {
            if (error.isNotEmpty()) {
                Text(
                    error,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        item {

            Button(
                onClick = {

                    val v = vessel.toIntOrNull()
                    val c = chair.toIntOrNull()
                    val d = days.toIntOrNull()

                    error = when {

                        name.isBlank() ->
                            "Enter customer name"

                        !isValidDate(start) ->
                            "Enter a valid date (YYYY-MM-DD)"

                        d == null || d <= 0 ->
                            "Enter valid rental days"

                        v == null || v < 0 ->
                            "Enter valid vessel quantity"

                        c == null || c < 0 ->
                            "Enter valid chair quantity"

                        v > availableVessels ->
                            "Not enough vessels available"

                        c > availableChairs ->
                            "Not enough chairs available"

                        v + c == 0 ->
                            "Enter at least one rental item"

                        else -> ""
                    }

                    if (error.isEmpty() && v != null && c != null && d != null) {

                        onSave(
                            Rental(
                                customerName = name,
                                phone = phone,
                                address = address,
                                startDate = start,
                                days = d,
                                returnDate = returnDate,
                                vesselQty = v,
                                chairQty = c
                            )
                        )
                    }
                }
            ) {
                Text("SAVE RENTAL")
            }
        }
    }
}

// COMMON TEXT FIELD
@Composable
fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit
) {

    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
}

// RENTAL RECORDS
@Composable
fun RentalList(
    rentals: List<Rental>,
    onReturn: (Long) -> Unit
) {

    var query by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            "Rental Records",
            style = MaterialTheme.typography.headlineMedium
        )

        Field("Search Customer", query) {
            query = it
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            items(
                rentals.filter {
                    it.customerName.contains(query, true) ||
                    it.phone.contains(query, true)
                }
            ) { rental ->

                Card {

                    Column(
                        Modifier.padding(15.dp)
                    ) {

                        Text(
                            rental.customerName,
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text("Phone: ${rental.phone}")
                        Text("Address: ${rental.address}")

                        Text(
                            "Vessels: ${rental.vesselQty} | Chairs: ${rental.chairQty}"
                        )

                        Text("Rental: ${rental.days} day(s)")
                        Text("Return: ${rental.returnDate}")
                        Text("Status: ${rental.status}")

                        if (rental.status == "ACTIVE") {

                            Button(
                                onClick = {
                                    onReturn(rental.id)
                                }
                            ) {
                                Text("MARK RETURNED")
                            }
                        }
                    }
                }
            }
        }
    }
}

// INVENTORY
@Composable
fun InventoryScreen(
    inv: Inventory,
    onSave: (Int, Int) -> Unit
) {

    // FIX 3: Refresh fields when database inventory changes
    var vessels by remember(inv.totalVessels) {
        mutableStateOf(inv.totalVessels.toString())
    }

    var chairs by remember(inv.totalChairs) {
        mutableStateOf(inv.totalChairs.toString())
    }

    var error by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            "Inventory",
            style = MaterialTheme.typography.headlineMedium
        )

        Field("Total Vessels", vessels) {
            vessels = it
            error = ""
        }

        Field("Total Chairs", chairs) {
            chairs = it
            error = ""
        }

        if (error.isNotEmpty()) {
            Text(
                error,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = {

                val v = vessels.toIntOrNull()
                val c = chairs.toIntOrNull()

                if (v == null || c == null || v < 0 || c < 0) {

                    error = "Enter valid non-negative quantities"

                } else {

                    onSave(v, c)
                    error = ""
                }
            }
        ) {
            Text("UPDATE INVENTORY")
        }
    }
}

// DATE FUNCTIONS
fun today(): String {

    return SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.US
    ).format(Date())
}

fun isValidDate(value: String): Boolean {

    return try {

        val format = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        )

        format.isLenient = false

        val date = format.parse(value)

        date != null && format.format(date) == value

    } catch (e: Exception) {

        false
    }
}

fun addDays(s: String, n: Int): String {

    return try {

        val format = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        )

        format.isLenient = false

        val date = format.parse(s)
            ?: return today()

        Calendar.getInstance().apply {
            time = date
            add(Calendar.DAY_OF_MONTH, n)
        }.time.let {
            format.format(it)
        }

    } catch (e: Exception) {

        today()
    }
}
