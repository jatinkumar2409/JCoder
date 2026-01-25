package com.example.reports_ui.screens.reports

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.composables.AppBar.GenericAppBar
import com.example.composables.utils.AppButton
import com.example.utils.dtos.ReportDTO
import java.util.UUID


@Composable
fun ReportsScreen(contentType : String , contentId : String , reportedBy : String , viewModel: ReportScreenViewModel , onBack : () -> Unit){
    var reportBody by rememberSaveable {
        mutableStateOf("")
    }
    var enabled by rememberSaveable {
        mutableStateOf(true)
    }
    val networkStatus by viewModel.networkStatus.collectAsStateWithLifecycle()
    val context = LocalContext.current
    Scaffold(modifier = Modifier.fillMaxSize() , topBar = {
        GenericAppBar {
onBack()
        }
    }) { ip ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(ip)){
            Text(text = "Report Issue" , fontSize = 24.sp , modifier = Modifier.padding(4.dp))
            Text(text = "Describe what you found inappropriate in this $contentType in not more than 500 words" , modifier = Modifier.padding(4.dp))
            OutlinedTextField(
                value = reportBody , onValueChange = {
                    if (reportBody.length <= 500){
                        reportBody = it
                    }
                } , maxLines = 8 , modifier = Modifier
                    .fillMaxHeight(0.5f)
                    .fillMaxWidth()
                    .padding(8.dp)
            , colors = TextFieldDefaults.colors(
                unfocusedContainerColor = Color.Transparent , focusedContainerColor = Color.Transparent ,
                unfocusedIndicatorColor = Color.Gray , focusedIndicatorColor = Color.Gray

            ))
            AppButton(text = "Report" , enabled = enabled) {
             if (networkStatus){
                 if (reportBody.trim().isNotEmpty()){
                     val report = ReportDTO(
                         reportId = UUID.randomUUID().toString(),
                         contentType = contentType,
                         contentId = contentId,
                         reportBody = reportBody,
                         reportedBy = reportedBy,
                         reportedAt = System.currentTimeMillis(),
                     )
                     viewModel.submitReport(report , onSuccess = {
                         Toast.makeText(context, "Report Submitted", Toast.LENGTH_SHORT).show()
                         enabled = false
                         onBack()
                     }){
                         Toast.makeText(context, "Failed to add report ", Toast.LENGTH_SHORT).show()
                     }
                 }
             }
                else{
                 Toast.makeText(context, "Connect to internet", Toast.LENGTH_SHORT).show()
             }
            }
        }
    }
}