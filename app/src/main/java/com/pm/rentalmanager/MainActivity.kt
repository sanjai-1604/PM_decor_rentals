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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pm.rentalmanager.data.*
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PMRentalApp() }
    }
}

class RentalViewModel(private val db: AppDatabase) : androidx.lifecycle.ViewModel() {
    val rentals = db.rentalDao().all()
    val inventory = db.inventoryDao().get()
    suspend fun add(r: Rental) = db.rentalDao().insert(r)
    suspend fun returned(id: Long) = db.rentalDao().markReturned(id)
    suspend fun saveInventory(v:Int,c:Int)=db.inventoryDao().save(Inventory(1,v,c))
}

@Composable
fun PMRentalApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val vm = remember { RentalViewModel(AppDatabase.get(context)) }
    val rentals by vm.rentals.collectAsState(emptyList())
    val inv by vm.inventory.collectAsState(null)
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf(0) }

    MaterialTheme {
        Scaffold(
            topBar={ TopAppBar(title={ Text("PM Decoration & Rental") }) },
            bottomBar={
                NavigationBar {
                    listOf("Dashboard","New Rental","Rentals","Inventory").forEachIndexed { i,n ->
                        NavigationBarItem(selected=tab==i,onClick={tab=i},icon={},label={Text(n)})
                    }
                }
            }
        ){ pad ->
            Box(Modifier.padding(pad).fillMaxSize()) {
                when(tab) {
                    0 -> Dashboard(rentals, inv ?: Inventory())
                    1 -> NewRental(rentals, inv ?: Inventory(), onSave={r ->
                        scope.launch { vm.add(r); tab=2 }
                    })
                    2 -> RentalList(rentals, onReturn={id->scope.launch{vm.returned(id)}})
                    3 -> InventoryScreen(inv ?: Inventory(), onSave={v,c->scope.launch{vm.saveInventory(v,c)}})
                }
            }
        }
    }
}

@Composable
fun Dashboard(rentals:List<Rental>, inv:Inventory) {
    val active=rentals.filter{it.status=="ACTIVE"}
    val rv=active.sumOf{it.vesselQty}; val rc=active.sumOf{it.chairQty}
    LazyColumn(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
        item { Text("Dashboard", style=MaterialTheme.typography.headlineMedium) }
        item { Card { Column(Modifier.padding(18.dp)) {
            Text("Vessels"); Text("Total: ${inv.totalVessels}"); Text("Available: ${inv.totalVessels-rv}"); Text("Rented: $rv")
        }}}
        item { Card { Column(Modifier.padding(18.dp)) {
            Text("Chairs"); Text("Total: ${inv.totalChairs}"); Text("Available: ${inv.totalChairs-rc}"); Text("Rented: $rc")
        }}}
        item { Card { Column(Modifier.padding(18.dp)) {
            Text("Active Rentals"); Text(active.size.toString(), style=MaterialTheme.typography.headlineLarge)
        }}}
    }
}

@Composable
fun NewRental(rentals:List<Rental>, inv:Inventory, onSave:(Rental)->Unit) {
    var name by remember{mutableStateOf("")}; var phone by remember{mutableStateOf("")}
    var address by remember{mutableStateOf("")}; var start by remember{mutableStateOf(today())}
    var days by remember{mutableStateOf("1")}; var vessel by remember{mutableStateOf("0")}; var chair by remember{mutableStateOf("0")}
    val active=rentals.filter{it.status=="ACTIVE"}
    val avV=inv.totalVessels-active.sumOf{it.vesselQty}; val avC=inv.totalChairs-active.sumOf{it.chairQty}
    val returnDate=addDays(start,days.toIntOrNull()?:1)
    LazyColumn(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
        item{Text("New Rental",style=MaterialTheme.typography.headlineMedium)}
        item{Field("Customer Name",name){name=it}}
        item{Field("Phone Number",phone){phone=it}}
        item{Field("Address",address){address=it}}
        item{Field("Start Date (YYYY-MM-DD)",start){start=it}}
        item{Field("Number of Days",days){days=it}}
        item{Text("Available Vessels: $avV")}
        item{Field("Number of Vessels",vessel){vessel=it}}
        item{Text("Available Chairs: $avC")}
        item{Field("Number of Chairs",chair){chair=it}}
        item{Text("Return Date: $returnDate")}
        item{Button(onClick={
            val v=vessel.toIntOrNull()?:0; val c=chair.toIntOrNull()?:0; val d=days.toIntOrNull()?:1
            if(name.isNotBlank() && d>0 && v<=avV && c<=avC && v+c>0)
                onSave(Rental(customerName=name,phone=phone,address=address,startDate=start,days=d,returnDate=returnDate,vesselQty=v,chairQty=c))
        }){Text("SAVE RENTAL")}}
    }
}

@Composable
fun Field(label:String,value:String,onChange:(String)->Unit){
    OutlinedTextField(value=value,onValueChange=onChange,label={Text(label)},modifier=Modifier.fillMaxWidth())
}

@Composable
fun RentalList(rentals:List<Rental>,onReturn:(Long)->Unit){
    var q by remember{mutableStateOf("")}
    Column(Modifier.padding(16.dp)){
        Text("Rental Records",style=MaterialTheme.typography.headlineMedium)
        Field("Search customer",q){q=it}
        LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp)){
            items(rentals.filter{it.customerName.contains(q,true) || it.phone.contains(q,true)}){r->
                Card{Column(Modifier.padding(15.dp)){
                    Text(r.customerName,style=MaterialTheme.typography.titleLarge)
                    Text("Phone: ${r.phone}")
                    Text("Address: ${r.address}")
                    Text("Vessels: ${r.vesselQty} | Chairs: ${r.chairQty}")
                    Text("Rental: ${r.days} day(s) | Return: ${r.returnDate}")
                    Text("Status: ${r.status}")
                    if(r.status=="ACTIVE") Button(onClick={onReturn(r.id)}){Text("MARK RETURNED")}
                }}
            }
        }
    }
}

@Composable
fun InventoryScreen(inv:Inventory,onSave:(Int,Int)->Unit){
    var v by remember{mutableStateOf(inv.totalVessels.toString())}; var c by remember{mutableStateOf(inv.totalChairs.toString())}
    Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
        Text("Inventory",style=MaterialTheme.typography.headlineMedium)
        Field("Total Vessels",v){v=it}; Field("Total Chairs",c){c=it}
        Button(onClick={onSave(v.toIntOrNull()?:0,c.toIntOrNull()?:0)}){Text("UPDATE INVENTORY")}
    }
}
fun today()=SimpleDateFormat("yyyy-MM-dd",Locale.US).format(Date())
fun addDays(s:String,n:Int):String=try{val f=SimpleDateFormat("yyyy-MM-dd",Locale.US); val d=f.parse(s)!!; Calendar.getInstance().apply{time=d;add(Calendar.DATE,n)}.time.let{f.format(it)}}catch(_:Exception){today()}