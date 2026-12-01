package com.gtech.samplefood.ui.screens.address

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.gtech.samplefood.data.mock.MockData
import com.gtech.samplefood.domain.model.Address
import com.gtech.samplefood.domain.repository.AddressRepository
import com.gtech.samplefood.domain.usecase.AddressValidator
import com.gtech.samplefood.ui.common.LocalSnackbar
import com.gtech.samplefood.ui.common.appViewModel
import com.gtech.samplefood.ui.components.AppCard
import com.gtech.samplefood.ui.components.AppTopBar
import com.gtech.samplefood.ui.components.ConfirmDialog
import com.gtech.samplefood.ui.components.EmptyState
import com.gtech.samplefood.ui.components.PrimaryButton
import com.gtech.samplefood.ui.screens.checkout.addressIcon
import com.gtech.samplefood.ui.theme.BrandColors
import com.gtech.samplefood.ui.theme.Dimens
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ---------------- List ----------------

class AddressesViewModel(private val repo: AddressRepository) : ViewModel() {
    val addresses = repo.addresses.map<List<Address>, List<Address>?> { it }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    fun delete(id: Long) { viewModelScope.launch { repo.delete(id) } }
    fun setDefault(id: Long) { viewModelScope.launch { repo.setDefault(id) } }
}

@Composable
fun AddressesScreen(onBack: () -> Unit, onAdd: () -> Unit, onEdit: (Long) -> Unit) {
    val vm = appViewModel { c, _ -> AddressesViewModel(c.addressRepository) }
    val addresses by vm.addresses.collectAsStateWithLifecycle()
    var toDelete by remember { mutableStateOf<Address?>(null) }

    Scaffold(
        containerColor = BrandColors.Background,
        contentWindowInsets = WindowInsets(0),
        topBar = { AppTopBar("Saved Addresses", onBack) },
        bottomBar = {
            Surface(color = Color.White, shadowElevation = 12.dp) {
                PrimaryButton("Add New Address", onAdd, Modifier.fillMaxWidth().navigationBarsPadding().padding(Dimens.SpaceL), icon = Icons.Rounded.Add)
            }
        },
    ) { padding ->
        val list = addresses ?: return@Scaffold
        if (list.isEmpty()) {
            EmptyState(Icons.Rounded.LocationOff, "No saved addresses", "Add an address to speed up checkout.", Modifier.padding(padding).padding(top = 40.dp))
            return@Scaffold
        }
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(Dimens.ScreenPadding), verticalArrangement = Arrangement.spacedBy(Dimens.SpaceM)) {
            items(list, key = { it.id }) { address ->
                AppCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(addressIcon(address.label), null, tint = BrandColors.Primary)
                        Text(" ${address.label}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        if (address.isDefault) Text("DEFAULT", style = MaterialTheme.typography.labelSmall, color = BrandColors.AccentDark)
                    }
                    Text(address.singleLine, style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextMuted, modifier = Modifier.padding(top = Dimens.SpaceS))
                    Text("${address.recipientName} • ${address.phone}", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
                    Row(Modifier.padding(top = Dimens.SpaceS)) {
                        TextButton(onClick = { onEdit(address.id) }) { Text("Edit", color = BrandColors.Primary, style = MaterialTheme.typography.labelLarge) }
                        if (!address.isDefault) TextButton(onClick = { vm.setDefault(address.id) }) { Text("Set as default", color = BrandColors.Primary, style = MaterialTheme.typography.labelLarge) }
                        TextButton(onClick = { toDelete = address }) { Text("Delete", color = BrandColors.Error, style = MaterialTheme.typography.labelLarge) }
                    }
                }
            }
        }
    }
    toDelete?.let { address ->
        ConfirmDialog(
            "Delete address?", "Remove \"${address.label}\" from your saved addresses?", "Delete",
            onConfirm = { vm.delete(address.id); toDelete = null }, onDismiss = { toDelete = null },
            destructive = true, icon = Icons.Rounded.DeleteOutline,
        )
    }
}

// ---------------- Add / Edit ----------------

data class AddressForm(
    val id: Long = 0,
    val label: String = "Home",
    val name: String = MockData.customer.name,
    val phone: String = MockData.customer.phone.filter { it.isDigit() }.takeLast(10),
    val line1: String = "",
    val line2: String = "",
    val landmark: String = "",
    val city: String = "",
    val pincode: String = "",
    val isDefault: Boolean = false,
    val errors: Map<String, String> = emptyMap(),
    val loaded: Boolean = false,
)

class AddressEditViewModel(private val repo: AddressRepository, savedState: SavedStateHandle) : ViewModel() {
    private val editId = savedState.get<Long>("addressId")?.takeIf { it > 0 }
    val isEdit = editId != null
    private val _form = MutableStateFlow(AddressForm(loaded = editId == null))
    val form: StateFlow<AddressForm> = _form.asStateFlow()

    init {
        editId?.let { id ->
            viewModelScope.launch {
                repo.get(id)?.let { a ->
                    _form.value = AddressForm(a.id, a.label, a.recipientName, a.phone.filter { it.isDigit() }.takeLast(10), a.line1, a.line2, a.landmark, a.city, a.pincode, a.isDefault, loaded = true)
                } ?: _form.update { it.copy(loaded = true) }
            }
        }
    }

    fun update(transform: (AddressForm) -> AddressForm) = _form.update { transform(it).copy(errors = emptyMap()) }

    private fun validate(f: AddressForm) = AddressValidator.validate(f.label, f.name, f.phone, f.line1, f.city, f.pincode)

    fun save(onSaved: () -> Unit) {
        val f = _form.value
        val errors = validate(f)
        if (errors.isNotEmpty()) { _form.update { it.copy(errors = errors) }; return }
        viewModelScope.launch {
            val digits = f.phone
            repo.save(
                Address(
                    id = f.id, label = f.label.trim(), recipientName = f.name.trim(),
                    phone = "+91 ${digits.take(5)} ${digits.drop(5)}",
                    line1 = f.line1.trim(), line2 = f.line2.trim(), landmark = f.landmark.trim(),
                    city = f.city.trim(), pincode = f.pincode, isDefault = f.isDefault,
                ),
            )
            onSaved()
        }
    }
}

@Composable
fun AddressEditScreen(onBack: () -> Unit) {
    val vm = appViewModel { c, s -> AddressEditViewModel(c.addressRepository, s) }
    val form by vm.form.collectAsStateWithLifecycle()
    val snackbar = LocalSnackbar.current
    val scope = rememberCoroutineScope()
    var customLabel by remember { mutableStateOf(false) }
    LaunchedEffect(form.loaded) { if (form.loaded && form.label !in listOf("Home", "Work")) customLabel = true }

    Scaffold(
        containerColor = BrandColors.Background,
        contentWindowInsets = WindowInsets(0),
        topBar = { AppTopBar(if (vm.isEdit) "Edit Address" else "Add New Address", onBack) },
        bottomBar = {
            Surface(color = Color.White, shadowElevation = 12.dp) {
                PrimaryButton(
                    "Save Address",
                    { vm.save { onBack(); scope.launch { snackbar.showSnackbar("Address saved") } } },
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(Dimens.SpaceL),
                    icon = Icons.Rounded.Save,
                )
            }
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(Dimens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpaceM),
        ) {
            Text("Save as", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceS)) {
                listOf("Home", "Work").forEach { label ->
                    LabelChip(label, !customLabel && form.label == label) { customLabel = false; vm.update { it.copy(label = label) } }
                }
                LabelChip("Other", customLabel) { customLabel = true; vm.update { it.copy(label = if (it.label in listOf("Home", "Work")) "" else it.label) } }
            }
            if (customLabel) FormField("Label (e.g. Parents' home)", form.label, form.errors["label"]) { v -> vm.update { it.copy(label = v.take(20)) } }
            FormField("Recipient name *", form.name, form.errors["name"], capitalization = KeyboardCapitalization.Words) { v -> vm.update { it.copy(name = v.take(40)) } }
            FormField("Mobile number *", form.phone, form.errors["phone"], keyboard = KeyboardType.Phone, prefix = "+91 ") { v -> vm.update { it.copy(phone = v.filter(Char::isDigit).take(10)) } }
            FormField("Flat / House no., Building *", form.line1, form.errors["line1"], capitalization = KeyboardCapitalization.Words) { v -> vm.update { it.copy(line1 = v.take(80)) } }
            FormField("Street, Area", form.line2, null, capitalization = KeyboardCapitalization.Words) { v -> vm.update { it.copy(line2 = v.take(80)) } }
            FormField("Landmark", form.landmark, null, capitalization = KeyboardCapitalization.Words) { v -> vm.update { it.copy(landmark = v.take(60)) } }
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.SpaceM)) {
                FormField("City *", form.city, form.errors["city"], Modifier.weight(1f), capitalization = KeyboardCapitalization.Words) { v -> vm.update { it.copy(city = v.take(40)) } }
                FormField("PIN code *", form.pincode, form.errors["pincode"], Modifier.weight(1f), keyboard = KeyboardType.Number) { v -> vm.update { it.copy(pincode = v.filter(Char::isDigit).take(6)) } }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(form.isDefault, { c -> vm.update { it.copy(isDefault = c) } }, colors = CheckboxDefaults.colors(checkedColor = BrandColors.Primary))
                Text("Set as default delivery address", style = MaterialTheme.typography.bodyMedium)
            }
            Text("Use demo details only — this demo stores addresses on this device.", style = MaterialTheme.typography.bodySmall, color = BrandColors.TextMuted)
        }
    }
}

@Composable
private fun LabelChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected, onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
        leadingIcon = { Icon(addressIcon(label), null, Modifier.size(16.dp)) },
        shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BrandColors.Primary, selectedLabelColor = Color.White, selectedLeadingIconColor = Color.White, containerColor = Color.White),
    )
}

@Composable
private fun FormField(
    label: String,
    value: String,
    error: String?,
    modifier: Modifier = Modifier.fillMaxWidth(),
    keyboard: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
    prefix: String? = null,
    onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        prefix = prefix?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard, capitalization = capitalization),
        shape = RoundedCornerShape(Dimens.RadiusM),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = BrandColors.Primary, unfocusedBorderColor = BrandColors.Outline,
            focusedLabelColor = BrandColors.Primary, focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
        ),
        modifier = modifier,
    )
}
