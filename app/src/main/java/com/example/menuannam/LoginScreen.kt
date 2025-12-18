package com.example.menuannam

import android.database.sqlite.SQLiteConstraintException
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogInScreen(
    email: String,
    onEmailChange: (String) -> Unit,
    changeMessage: (String) -> Unit = {},
    networkService: NetworkService,
    onToken: () -> Unit
) {
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        changeMessage("Đây là bottom bar của log in screen")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("Email") },
            placeholder = { Text("Enter your email") },
            modifier = Modifier
                .semantics { contentDescription = "Email Input" }
                .fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally)
        ) {
            Button(
                modifier = Modifier.semantics { contentDescription = "Enter" },
                enabled = true,
                onClick = {
                    scope.launch {
                        try {
                            val result = withContext(Dispatchers.IO) {
                                networkService.generateToken(email= UserCredential(email))
                            }

                            if (result.code == 200) {
                                changeMessage("The Token has been sent successfully")
                                onToken()
                            } else {
                                changeMessage("Failed message ${result.code}")
                            }
                        } catch (e: SQLiteConstraintException) {
                            changeMessage("Flash card already exists in your database.")
                        } catch (e: Exception) {
                            changeMessage("Unexpected Error")
                        }
                    }
                }
            ) {
                Text("Enter")
            }
        }
    }
}
