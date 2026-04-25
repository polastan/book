package com.example.contactbookapp

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.example.contactbookapp.ui.theme.ContactBookAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ContactBookAppTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = { callPhone(context, "+74951234567") },  // Исправлено: передаем номер
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.call))
        }

        Button(
            onClick = { sendEmail(context, "contact@example.com", "Контактная информация") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.email))
        }

        Button(
            onClick = { openMap(context, 60.0237, 30.2289, "Наш офис") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.map))
        }

        Button(
            onClick = { shareContact(context, context.getString(R.string.contact_text)) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.share))
        }
    }
}

// Функция для звонка (исправлена: добавлен параметр phoneNumber)
fun callPhone(context: Context, phoneNumber: String) {
    val intent = Intent(Intent.ACTION_DIAL, "tel:$phoneNumber".toUri())
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, context.getString(R.string.no_dial_app), Toast.LENGTH_SHORT).show()
    }
}

// Функция для отправки email
fun sendEmail(context: Context, email: String, subject: String) {
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = "mailto:$email".toUri()
        putExtra(Intent.EXTRA_SUBJECT, subject)
    }
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, context.getString(R.string.no_email_app), Toast.LENGTH_SHORT).show()
    }
}

// Функция для показа на карте (вынесена из sendEmail)
fun openMap(context: Context, latitude: Double, longitude: Double, label: String) {
    val gmmIntentUri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($label)")
    val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
    mapIntent.setPackage("com.google.android.apps.maps")

    if (mapIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(mapIntent)
    } else {
        val webIntent = Intent(Intent.ACTION_VIEW,
            Uri.parse("https://maps.google.com/?q=$latitude,$longitude"))
        if (webIntent.resolveActivity(context.packageManager) != null) {
            context.startActivity(webIntent)
        } else {
            Toast.makeText(context, context.getString(R.string.no_map_app), Toast.LENGTH_SHORT).show()
        }
    }
}

// Функция для шаринга контакта (вынесена из sendEmail)
fun shareContact(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooserTitle = context.getString(R.string.share_title)
    val chooser = Intent.createChooser(intent, chooserTitle)
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, context.getString(R.string.no_share_app), Toast.LENGTH_SHORT).show()
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ContactBookAppTheme {
        MainScreen()
    }
}