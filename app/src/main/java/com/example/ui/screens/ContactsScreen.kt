package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.EmergencyContact
import com.example.ui.viewmodel.SafeStepsViewModel

@Composable
fun ContactsScreen(viewModel: SafeStepsViewModel) {
    val contacts by viewModel.contacts.collectAsState()
    val scrollState = rememberScrollState()

    // State to track which contact card is being edited
    var editingIndex by remember { mutableStateOf<Int?>(null) }
    var editName by remember { mutableStateOf("") }
    var editPhone by remember { mutableStateOf("") }
    var editEmail by remember { mutableStateOf("") }
    var editRelationship by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SafeBackground)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Title Banner
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Contacts,
                contentDescription = null,
                tint = SafeAccent,
                modifier = Modifier
                    .size(44.dp)
                    .background(SafeCard, shape = RoundedCornerShape(12.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .padding(8.dp)
            )
            Column {
                Text("Emergency Contacts", color = OnSafeText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Configure up to 3 guardians for instant alerts", color = OnSafeTextMuted, fontSize = 12.sp)
            }
        }

        // Warning Notice
        Card(
            colors = CardDefaults.cardColors(containerColor = SafeAccent.copy(alpha = 0.12f)),
            border = BorderStroke(1.dp, SafeAccent.copy(alpha = 0.25f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.PriorityHigh, contentDescription = null, tint = SafeAccent, modifier = Modifier.size(20.dp))
                Text(
                    text = "When SOS is triggered, a live SMS/email containing your real-time coordinates will be instantly dispatched to these contacts.",
                    color = OnSafeText,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }

        // 2. Map through 3 potential contacts
        for (i in 0..2) {
            val contact = contacts.getOrNull(i)
            val isEditing = editingIndex == i

            if (isEditing) {
                // Editing Form Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = SafeCard),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("edit_contact_card_$i")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Configure Guardian #${i + 1}",
                            color = SafeAccent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("Guardian Name", color = OnSafeTextMuted) },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = SafePurpleLight) },
                            modifier = Modifier.fillMaxWidth().testTag("edit_contact_name_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SafePurple,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                                focusedTextColor = OnSafeText,
                                unfocusedTextColor = OnSafeText
                            ),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = editPhone,
                            onValueChange = { editPhone = it },
                            label = { Text("Phone Number", color = OnSafeTextMuted) },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = SafePurpleLight) },
                            modifier = Modifier.fillMaxWidth().testTag("edit_contact_phone_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SafePurple,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                                focusedTextColor = OnSafeText,
                                unfocusedTextColor = OnSafeText
                            ),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = editEmail,
                            onValueChange = { editEmail = it },
                            label = { Text("Email Address (for EmailJS)", color = OnSafeTextMuted) },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = SafePurpleLight) },
                            modifier = Modifier.fillMaxWidth().testTag("edit_contact_email_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SafePurple,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                                focusedTextColor = OnSafeText,
                                unfocusedTextColor = OnSafeText
                            ),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = editRelationship,
                            onValueChange = { editRelationship = it },
                            label = { Text("Relationship (e.g. Mother, Husband)", color = OnSafeTextMuted) },
                            leadingIcon = { Icon(Icons.Default.Group, contentDescription = null, tint = SafePurpleLight) },
                            modifier = Modifier.fillMaxWidth().testTag("edit_contact_rel_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SafePurple,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                                focusedTextColor = OnSafeText,
                                unfocusedTextColor = OnSafeText
                            ),
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { editingIndex = null },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = OnSafeTextMuted),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
                            ) {
                                Text("Cancel", fontSize = 13.sp)
                            }

                            Button(
                                onClick = {
                                    viewModel.addOrUpdateContact(i, editName, editPhone, editEmail, editRelationship)
                                    editingIndex = null
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = SafePurple),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Save", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            } else {
                // Static Detail Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = SafeCard),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = if (contact != null) SafeGreen else OnSafeTextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Guardian #${i + 1}" + if (contact != null) " (${contact.relationship})" else "",
                                    color = OnSafeText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }

                            Text(
                                text = if (contact != null) "Modify" else "Configure",
                                color = SafePurpleLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .clickable {
                                        editingIndex = i
                                        editName = contact?.name ?: ""
                                        editPhone = contact?.phone ?: ""
                                        editEmail = contact?.email ?: ""
                                        editRelationship = contact?.relationship ?: ""
                                    }
                                    .testTag("configure_contact_btn_$i")
                            )
                        }

                        Divider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)

                        if (contact != null) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Badge, contentDescription = null, tint = OnSafeTextMuted, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = contact.name, color = OnSafeText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Phone, contentDescription = null, tint = OnSafeTextMuted, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = contact.phone, color = OnSafeText, fontSize = 13.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Email, contentDescription = null, tint = OnSafeTextMuted, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = contact.email, color = OnSafeText, fontSize = 13.sp)
                                }
                            }
                        } else {
                            Text(
                                text = "No emergency contact configured yet.",
                                color = OnSafeTextMuted,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
