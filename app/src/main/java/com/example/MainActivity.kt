package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilePresent
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.ViewModelProvider
import coil.compose.AsyncImage
import com.example.data.AcademicDocument
import com.example.data.AppDatabase
import com.example.data.DocumentRepository
import com.example.ui.DocumentViewModel
import com.example.ui.DocumentViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Initialize Room Database, Dao, and Repository
    val database = AppDatabase.getDatabase(applicationContext)
    val dao = database.documentDao()
    val repository = DocumentRepository(dao)

    // Instantiate State Management ViewModel
    val factory = DocumentViewModelFactory(repository)
    val viewModel = ViewModelProvider(this, factory)[DocumentViewModel::class.java]

    setContent {
      MyApplicationTheme {
        Scaffold(
          modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
          DashboardScreen(
            modifier = Modifier.padding(innerPadding),
            viewModel = viewModel
          )
        }
      }
    }
  }
}

@Composable
fun DashboardScreen(
  modifier: Modifier = Modifier,
  viewModel: DocumentViewModel
) {
  val context = LocalContext.current
  val documents by viewModel.documents.collectAsState()
  val selectedSem by viewModel.selectedSemester.collectAsState()
  val selectedCat by viewModel.selectedCategory.collectAsState()
  val searchQuery by viewModel.searchQuery.collectAsState()
  val selectedDoc by viewModel.selectedDocument.collectAsState()
  val isUploading by viewModel.isUploading.collectAsState()
  val isSyncing by viewModel.isSyncing.collectAsState()

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    val isWideScreen = maxWidth >= 768.dp

    // Reusable core component for Academic hub sidebar content
    @Composable
    fun LeftHubContent(isCompactHeader: Boolean) {
      Column(modifier = Modifier.fillMaxSize()) {
        // 1. UNIVERSITY BRAND HEADER
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(if (isCompactHeader) 130.dp else 180.dp)
        ) {
          AsyncImage(
            model = R.drawable.img_top_universities,
            contentDescription = "MIT & Stanford Universities Background",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            error = painterResource(id = android.R.drawable.ic_dialog_map)
          )

          // Soft ambient overlay
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(
                    Color(0xBBFFFFFF),
                    Color(0xEEF5F5F5)
                  )
                )
              )
          )

          // Header internal details
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(
                  text = "Arif.edu",
                  color = Color.Black,
                  fontSize = if (isCompactHeader) 22.sp else 26.sp,
                  fontWeight = FontWeight.Bold,
                  fontFamily = FontFamily.Serif,
                  modifier = Modifier.testTag("app_brand_title")
                )
                Text(
                  text = "Your Digital Campus Repository",
                  color = Color.Black,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Medium
                )
              }

              // Sync Control
              IconButton(
                onClick = {
                  if (!isSyncing) {
                    viewModel.syncAll()
                    Toast.makeText(context, "Cloud sync started...", Toast.LENGTH_SHORT).show()
                  }
                },
                modifier = Modifier
                  .background(Color(0xFFECEFF1), CircleShape)
                  .border(1.dp, Color.Black, CircleShape)
                  .size(if (isCompactHeader) 38.dp else 44.dp)
                  .testTag("sync_icon_button")
              ) {
                if (isSyncing) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = Color.Black,
                    strokeWidth = 2.dp
                  )
                } else {
                  Icon(
                    imageVector = Icons.Default.CloudSync,
                    contentDescription = "Cloud Synchronizer",
                    tint = Color.Black,
                    modifier = Modifier.size(18.dp)
                  )
                }
              }
            }

            // Student profile chip
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFECEFF1), RoundedCornerShape(8.dp))
                .border(0.5.dp, Color.Black.copy(0.2f), RoundedCornerShape(8.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.School,
                  contentDescription = "Student Icon",
                  tint = Color.Black,
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = "Arif Hussain | BSCS (AI)",
                  color = Color.Black,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold
                )
              }
              Text(
                text = "Sem 2nd",
                color = Color.Black,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                  .background(Color.White, RoundedCornerShape(4.dp))
                  .border(0.5.dp, Color.Black, RoundedCornerShape(4.dp))
                  .padding(horizontal = 5.dp, vertical = 1.dp)
              )
            }
          }
        }

        // 2. SEARCH ENGINE
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFECEFF1))
            .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
          val keyboardController = LocalSoftwareKeyboardController.current
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.searchQuery.value = it },
            placeholder = { Text("Search handouts, labs, formulas...", fontSize = 13.sp) },
            leadingIcon = {
              Icon(Icons.Default.Search, contentDescription = "Search Selector", tint = Color.Black, modifier = Modifier.size(20.dp))
            },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                  Icon(Icons.Rounded.Close, contentDescription = "Clear search query", tint = Color.Gray)
                }
              }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = Color.Black,
              unfocusedBorderColor = Color.LightGray,
              focusedContainerColor = Color.White,
              unfocusedContainerColor = Color.White
            ),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("document_search_input")
          )
        }

        // 3. SEMESTER TRACK SELECTION ROW
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp, start = 12.dp, end = 12.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Academic Folder Track",
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = Color.Black
            )
            Text(
              text = "Sem $selectedSem",
              fontSize = 11.sp,
              color = Color.Black,
              fontWeight = FontWeight.Bold
            )
          }

          Spacer(modifier = Modifier.height(4.dp))

          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            items(8) { index ->
              val semesterNumber = index + 1
              val isCurrentSemester = semesterNumber == 2
              val isSelected = selectedSem == semesterNumber

              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .background(
                    when {
                      isSelected -> Color(0xFFB3E5FC)
                      isCurrentSemester -> Color(0xFFECEFF1)
                      else -> Color.White
                    }
                  )
                  .border(
                    width = 1.dp,
                    color = when {
                      isSelected -> Color.Black
                      isCurrentSemester -> Color.Gray
                      else -> Color(0xFFE0E0E0)
                    },
                    shape = RoundedCornerShape(8.dp)
                  )
                  .clickable {
                    viewModel.selectedSemester.value = semesterNumber
                    viewModel.searchQuery.value = ""
                  }
                  .padding(vertical = 6.dp, horizontal = 12.dp),
                contentAlignment = Alignment.Center
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = "Sem $semesterNumber",
                    fontSize = 11.sp,
                    fontWeight = if (isSelected || isCurrentSemester) FontWeight.Bold else FontWeight.Normal,
                    color = when {
                      isSelected -> Color.Black
                      isCurrentSemester -> Color.Black
                      else -> Color.Gray
                    }
                  )
                  if (isCurrentSemester) {
                    Spacer(modifier = Modifier.width(3.dp))
                    Box(
                      modifier = Modifier
                        .size(5.dp)
                        .background(Color(0xFF03A9F4), CircleShape)
                    )
                  }
                }
              }
            }
          }
        }

        // 4. FILE TYPES FILTER CHIPS
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          val categories = listOf(
            Triple("all", "All", Icons.Rounded.FilePresent),
            Triple("pdf", "PDF", Icons.Default.PictureAsPdf),
            Triple("ppt", "PPT", Icons.Default.Description),
            Triple("photo", "Diagrams", Icons.Default.Image)
          )

          categories.forEach { (catType, title, vectorIcon) ->
            val isSelected = selectedCat == catType
            Row(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(if (isSelected) Color(0xFFB3E5FC) else Color(0xFFECEFF1))
                .border(
                  width = 1.dp,
                  color = if (isSelected) Color.Black else Color.Transparent,
                  shape = RoundedCornerShape(16.dp)
                )
                .clickable { viewModel.selectedCategory.value = catType }
                .padding(vertical = 6.dp, horizontal = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center
            ) {
              Icon(
                imageVector = vectorIcon,
                contentDescription = title,
                tint = Color.Black,
                modifier = Modifier.size(11.dp)
              )
              Spacer(modifier = Modifier.width(2.dp))
              Text(
                text = title,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = Color.Black
              )
            }
          }
        }

        // 5. DOCUMENTS DISPLAY
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
        ) {
          if (documents.isEmpty()) {
            EmptyDocumentsPlaceholder(
              queryActive = searchQuery.isNotEmpty(),
              semesterActive = selectedSem
            )
          } else {
            LazyColumn(
              modifier = Modifier
                .fillMaxSize()
                .testTag("document_list"),
              contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 12.dp,
                end = 12.dp,
                top = 6.dp,
                bottom = if (isWideScreen) 32.dp else 100.dp
              ),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              items(documents) { doc ->
                DocumentCard(
                  document = doc,
                  onClick = { viewModel.selectedDocument.value = doc },
                  onDelete = { viewModel.deleteDocument(doc) }
                )
              }

              if (!isWideScreen) {
                // Inline footer for mobile vertically scrollable screen
                item {
                  AcademicBestOfLuckFooter()
                }
              }
            }
          }
        }
      }
    }

    if (isWideScreen) {
      // 🖥️ PC / Laptop Split screen Layout
      Row(modifier = Modifier.fillMaxSize()) {
        // Left Column (Study Hub Sidebar)
        Box(
          modifier = Modifier
            .width(360.dp)
            .fillMaxHeight()
            .background(Color.White)
            .drawBehind {
              drawLine(
                color = Color.LightGray.copy(0.4f),
                start = Offset(size.width, 0f),
                end = Offset(size.width, size.height),
                strokeWidth = 1.dp.toPx()
              )
            }
        ) {
          LeftHubContent(isCompactHeader = true)
        }

        // Right Column (Workspace details panel)
        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .background(Color(0xFFF4F6F8)) // High-comfort study workspace canvas
        ) {
          if (selectedDoc != null) {
            DocumentWorkspacePane(
              document = selectedDoc!!,
              onClose = { viewModel.selectedDocument.value = null },
              onDelete = { viewModel.deleteDocument(selectedDoc!!) }
            )
          } else {
            StudyDeskWelcomeHub(
              documentsCount = documents.size,
              recentSemester = selectedSem,
              isSyncing = isSyncing,
              onSync = { viewModel.syncAll() }
            )
          }
        }
      }
    } else {
      // 📱 Mobile Compact Layout
      Box(modifier = Modifier.fillMaxSize()) {
        LeftHubContent(isCompactHeader = false)
      }
    }

    // FLOATING ACTION COMPONENT FOR ADDING DOCUMENTS
    FloatingActionButton(
      onClick = { viewModel.isUploading.value = true },
      containerColor = Color(0xFFECEFF1),
      contentColor = Color.Black,
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(if (isWideScreen) 24.dp else 18.dp)
        .border(1.dp, Color.Black, RoundedCornerShape(16.dp))
        .testTag("add_document_fab")
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(Icons.Default.Add, contentDescription = "Add Document Meta")
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = "Add Doc", fontWeight = FontWeight.Bold, fontSize = 13.sp)
      }
    }

    // Modal view for compact screen only
    if (!isWideScreen) {
      selectedDoc?.let { doc ->
        DocumentViewerDialog(
          document = doc,
          onDismiss = { viewModel.selectedDocument.value = null }
        )
      }
    }

    // Add dialog (fits properly on both layout types)
    if (isUploading) {
      AddNewDocumentDialog(
        currentSemester = selectedSem,
        onDismiss = { viewModel.isUploading.value = false },
        onSave = { title, subject, fileType, desc, contentNote, cloudBackup ->
          viewModel.addDocument(title, subject, fileType, desc, contentNote, cloudBackup)
          viewModel.isUploading.value = false
        }
      )
    }
  }
}

@Composable
fun DocumentWorkspacePane(
  document: AcademicDocument,
  onClose: () -> Unit,
  onDelete: () -> Unit
) {
  var currentPage by remember(document.id) { mutableIntStateOf(1) }
  val totalPages = if (document.fileType.lowercase() == "pdf") 3 else 4

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(24.dp)
      .background(Color.White, RoundedCornerShape(16.dp))
      .border(1.dp, Color.Black, RoundedCornerShape(16.dp))
      .padding(20.dp)
  ) {
    // Pane Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
        val (backgroundColor, iconColor, iconVector) = when (document.fileType.lowercase()) {
          "pdf" -> Triple(Color(0xFFFFF0F0), Color(0xFFD32F2F), Icons.Default.PictureAsPdf)
          "ppt" -> Triple(Color(0xFFFFF8E1), Color(0xFFF57C00), Icons.Default.Description)
          else -> Triple(Color(0xFFE8F5E9), Color(0xFF388E3C), Icons.Default.Image)
        }
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = iconVector,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(20.dp)
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(
            text = document.title,
            color = Color.Black,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = "Course: ${document.courseName} | Semester ${document.semester} | Size: ${document.sizeKB} KB",
            color = Color.Gray,
            fontSize = 11.sp
          )
        }
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onDelete,
          modifier = Modifier.testTag("pane_delete_btn")
        ) {
          Icon(
            imageVector = Icons.Default.DeleteOutline,
            contentDescription = "Delete from Workspace",
            tint = Color(0xFFD32F2F)
          )
        }
        IconButton(
          onClick = onClose,
          modifier = Modifier.testTag("pane_close_btn")
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Close Workspace Pane",
            tint = Color.Black
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Document Reader content inside dynamic Box layout
    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(Color(0xFFF5F5F5))
        .border(1.dp, Color.Black.copy(0.15f), RoundedCornerShape(12.dp))
        .padding(16.dp)
    ) {
      if (document.fileType.lowercase() == "photo") {
        Column(
          modifier = Modifier.fillMaxSize(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          Text(
            text = "[ Interactive Lab Blueprint Canvas ]",
            color = Color.Black,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
          )
          Spacer(modifier = Modifier.height(16.dp))

          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(240.dp)
              .background(Color.White, RoundedCornerShape(12.dp))
              .border(1.dp, Color.Black.copy(0.2f), RoundedCornerShape(12.dp))
          ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              val width = size.width
              val height = size.height

              // Connect blueprint nodes
              drawLine(color = Color.Gray, start = Offset(width / 2f, 50f), end = Offset(width / 4f, height / 2f), strokeWidth = 3f)
              drawLine(color = Color.Gray, start = Offset(width / 2f, 50f), end = Offset(3 * width / 4f, height / 2f), strokeWidth = 3f)
              drawLine(color = Color.Gray, start = Offset(width / 4f, height / 2f), end = Offset(width / 8f, 4 * height / 5f), strokeWidth = 3f)
              drawLine(color = Color.Gray, start = Offset(width / 4f, height / 2f), end = Offset(3 * width / 8f, 4 * height / 5f), strokeWidth = 3f)

              drawCircle(color = Color.Black, radius = 35f, center = Offset(width / 2f, 50f))
              drawCircle(color = Color.DarkGray, radius = 30f, center = Offset(width / 4f, height / 2f))
              drawCircle(color = Color.DarkGray, radius = 30f, center = Offset(3 * width / 4f, height / 2f))
              drawCircle(color = Color.LightGray, radius = 25f, center = Offset(width / 8f, 4 * height / 5f))
              drawCircle(color = Color.LightGray, radius = 25f, center = Offset(3 * width / 8f, 4 * height / 5f))

              drawRect(
                color = Color.LightGray,
                size = size,
                style = Stroke(
                  width = 2f,
                  pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))
          Text(
            text = document.description,
            color = Color.Black,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp,
            modifier = Modifier.padding(horizontal = 24.dp)
          )
        }
      } else {
        Column(modifier = Modifier.fillMaxSize()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(Color(0xFFECEFF1), RoundedCornerShape(6.dp))
              .border(0.5.dp, Color.Black.copy(0.15f), RoundedCornerShape(6.dp))
              .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = if (document.fileType.lowercase() == "pdf") "PDF Handout (Page $currentPage/$totalPages)" else "Presentation Slides (Slide $currentPage/$totalPages)",
              color = Color.Black,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold
            )
            Icon(
              imageVector = if (document.fileType.lowercase() == "pdf") Icons.Default.Book else Icons.Default.Code,
              contentDescription = null,
              tint = Color.Black,
              modifier = Modifier.size(18.dp)
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Workspace reading subsegment (With vertical scrollable logs)
          Box(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .background(Color.White, RoundedCornerShape(8.dp))
              .border(0.5.dp, Color.Black.copy(0.15f), RoundedCornerShape(8.dp))
              .padding(16.dp)
          ) {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
            ) {
              if (document.contentNote.isNotBlank()) {
                Text(
                  text = document.contentNote,
                  color = Color.Black,
                  fontSize = 13.sp,
                  fontFamily = FontFamily.Monospace,
                  lineHeight = 18.sp
                )
              } else {
                Text(
                  text = "--- WORK DATA NOTATIONS ---\n\n" +
                         "Selected Handout: ${document.title}\n\n" +
                         "Subject content is configured locally and stored correctly.\n" +
                         "Reference Size: ${document.sizeKB} KB\n" +
                         "Timestamp: ${document.timestamp}\n\n" +
                         "--- Page End $currentPage ---",
                  color = Color.Black,
                  fontFamily = FontFamily.Monospace,
                  fontSize = 13.sp,
                  lineHeight = 18.sp
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          // Pager interactions
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Button(
              onClick = { if (currentPage > 1) currentPage-- },
              enabled = currentPage > 1,
              colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFECEFF1),
                contentColor = Color.Black,
                disabledContainerColor = Color(0xFFF5F5F5),
                disabledContentColor = Color.LightGray
              ),
              modifier = Modifier.weight(1f).border(0.5.dp, Color.Black, RoundedCornerShape(100.dp))
            ) {
              Text("Previous", fontSize = 13.sp)
            }

            Button(
              onClick = { if (currentPage < totalPages) currentPage++ },
              enabled = currentPage < totalPages,
              colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFECEFF1),
                contentColor = Color.Black,
                disabledContainerColor = Color(0xFFF5F5F5),
                disabledContentColor = Color.LightGray
              ),
              modifier = Modifier.weight(1f).border(0.5.dp, Color.Black, RoundedCornerShape(100.dp))
            ) {
              Text("Next", fontSize = 13.sp)
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Default.Info,
          contentDescription = null,
          tint = Color.Black,
          modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "Interactive Study Mode — Responsive Desktop Reader",
          fontSize = 11.sp,
          color = Color.Black,
          fontWeight = FontWeight.Medium
        )
      }

      Text(
        text = "Arif.edu desktop terminal",
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        color = Color.Gray
      )
    }
  }
}

@Composable
fun StudyDeskWelcomeHub(
  documentsCount: Int,
  recentSemester: Int,
  isSyncing: Boolean,
  onSync: () -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(24.dp)
      .verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    Column {
      // 1. WELCOME BOARD
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, Color.Black, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
        ) {
          AsyncImage(
            model = R.drawable.img_top_universities,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            error = painterResource(id = android.R.drawable.ic_dialog_map)
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(Color(0x88000000), Color(0xDD000000))
                )
              )
          )
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(18.dp),
            verticalArrangement = Arrangement.Center
          ) {
            Text(
              text = "Welcome to your Arif.edu Workspace",
              color = Color.White,
              fontSize = 20.sp,
              fontWeight = FontWeight.Bold,
              fontFamily = FontFamily.Serif
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "The ultimate digital study-assistant desktop terminal.",
              color = Color.White.copy(0.8f),
              fontSize = 12.sp
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      Text(
        text = "Campus Study Desk Overview",
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = Color.Black,
        modifier = Modifier.padding(bottom = 12.dp)
      )

      // Dual stat columns
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        Card(
          modifier = Modifier
            .weight(1f)
            .border(1.dp, Color.Black, RoundedCornerShape(12.dp)),
          colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Icon(
              imageVector = Icons.Default.School,
              contentDescription = null,
              tint = Color.Black,
              modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("Cataloged Docs", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
            Text("$documentsCount items", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.Black)
          }
        }

        Card(
          modifier = Modifier
            .weight(1f)
            .border(1.dp, Color.Black, RoundedCornerShape(12.dp)),
          colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Icon(
              imageVector = Icons.Default.Book,
              contentDescription = null,
              tint = Color.Black,
              modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("Active Folder", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
            Text("Sem $recentSemester", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.Black)
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Informative tips
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, Color.Black.copy(0.2f), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White)
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "💡 Study Workspace Tips",
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = Color.Black
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Click any academic document inside the Left Folder Track. It will instant-load directly on this Workspace panel! Swap handouts, study codes, and review lectures in one click without closing dialog overlays.",
            fontSize = 12.sp,
            color = Color.DarkGray,
            lineHeight = 16.sp
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Cloud Action segment
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, Color.Black, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFECEFF1))
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Cloud Backup Synchronizer", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.Black)
            Text("Upload changes immediately to safe campus server files.", fontSize = 11.sp, color = Color.DarkGray)
          }
          Button(
            onClick = onSync,
            enabled = !isSyncing,
            colors = ButtonDefaults.buttonColors(
              containerColor = Color.White,
              contentColor = Color.Black
            ),
            modifier = Modifier.border(1.dp, Color.Black, RoundedCornerShape(100.dp))
          ) {
            if (isSyncing) {
              CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.Black)
            } else {
              Text("Sync Now", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }

    // Footnotes
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = "🚀  Keep Coding, Keep Learning, Keep Growing!  🚀",
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        color = Color.Black.copy(0.6f)
      )
    }
  }
}

@Composable
fun DocumentCard(
  document: AcademicDocument,
  onClick: () -> Unit,
  onDelete: () -> Unit
) {
  var showDeleteButton by remember { mutableStateOf(false) }

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("doc_card_${document.id}"),
    colors = CardDefaults.cardColors(
      containerColor = Color.White
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      val (backgroundColor, iconColor, iconVector) = when (document.fileType.lowercase()) {
        "pdf" -> Triple(Color(0xFFFFF0F0), Color(0xFFD32F2F), Icons.Default.PictureAsPdf)
        "ppt" -> Triple(Color(0xFFFFF8E1), Color(0xFFF57C00), Icons.Default.Description)
        else -> Triple(Color(0xFFE8F5E9), Color(0xFF388E3C), Icons.Default.Image)
      }

      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(backgroundColor),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = iconVector,
          contentDescription = "Format Icon",
          tint = iconColor,
          modifier = Modifier.size(22.dp)
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(
        modifier = Modifier.weight(1f)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = document.courseName,
            color = Color.Black,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )

          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = if (document.isSynced) Icons.Default.CloudDone else Icons.Default.CloudSync,
              contentDescription = "Sync state badge",
              tint = Color.Black,
              modifier = Modifier.size(11.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
              text = if (document.isSynced) "Cloud Sync" else "Local Only",
              color = Color.Black,
              fontSize = 9.sp
            )
          }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
          text = document.title,
          color = Color.Black,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "${document.fileType.uppercase()} document",
            color = Color.Black,
            fontSize = 11.sp
          )
          Spacer(modifier = Modifier.width(6.dp))
          Box(
            modifier = Modifier
              .size(3.dp)
              .background(Color.Black.copy(0.3f), CircleShape)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "${document.sizeKB} KB",
            color = Color.Black,
            fontSize = 11.sp
          )
        }
      }

      if (showDeleteButton) {
        IconButton(
          onClick = {
            onDelete()
            showDeleteButton = false
          },
          modifier = Modifier.testTag("delete_document_btn")
        ) {
          Icon(
            imageVector = Icons.Default.DeleteOutline,
            contentDescription = "Delete Document",
            tint = Color(0xFFD32F2F)
          )
        }
      } else {
        IconButton(
          onClick = { showDeleteButton = true },
          modifier = Modifier.size(24.dp)
        ) {
          Icon(
            imageVector = Icons.Default.ExpandMore,
            contentDescription = "Options menu",
            tint = Color.LightGray
          )
        }
      }
    }
  }
}

@Composable
fun EmptyDocumentsPlaceholder(queryActive: Boolean, semesterActive: Int) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(32.dp),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Icon(
      imageVector = Icons.Rounded.InsertDriveFile,
      contentDescription = "No file matches query",
      tint = Color.Black.copy(alpha = 0.4f),
      modifier = Modifier.size(56.dp)
    )
    Spacer(modifier = Modifier.height(12.dp))
    Text(
      text = if (queryActive) "Refine search query" else "Semester $semesterActive folder is empty",
      fontWeight = FontWeight.Bold,
      color = Color.Black,
      fontSize = 16.sp
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = if (queryActive) "No documents match search inside Arif.edu." else "No handouts currently saved. Tap the (+) button below to catalog your first photo or PDF notes under this path.",
      textAlign = TextAlign.Center,
      fontSize = 12.sp,
      color = Color.Black
    )
  }
}

@Composable
fun AcademicBestOfLuckFooter() {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 16.dp),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(
      containerColor = Color(0xFFECEFF1)
    )
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, Color.Black, RoundedCornerShape(16.dp))
        .padding(18.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = "✨ ══════════════════════════ ✨",
        color = Color.Black.copy(0.3f),
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = "ＢＥＳＴ   ＯＦ   ＬＵＣＫ",
        color = Color.Black,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace,
        textAlign = TextAlign.Center,
        modifier = Modifier.testTag("best_of_luck_title")
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = "May 'Arif.edu' become the ultimate\ngateway to your success in BSCS.",
        color = Color.Black,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.Center,
        lineHeight = 18.sp
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = "Keep Coding, Keep Learning, Keep Growing!",
        color = Color.Black,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = "🚀  💻  📚",
        fontSize = 20.sp,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = "✨ ══════════════════════════ ✨",
        color = Color.Black.copy(0.3f),
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        textAlign = TextAlign.Center
      )
    }
  }
}

@Composable
fun DocumentViewerDialog(
  document: AcademicDocument,
  onDismiss: () -> Unit
) {
  var currentPage by remember { mutableIntStateOf(1) }
  val totalPages = if (document.fileType.lowercase() == "pdf") 3 else 4

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth(0.95f)
        .fillMaxHeight(0.85f)
        .clip(RoundedCornerShape(16.dp))
        .border(1.dp, Color.Black, RoundedCornerShape(16.dp)),
      color = Color.White
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(16.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = document.title,
              color = Color.Black,
              fontSize = 16.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "Format: ${document.fileType.uppercase()} | Course: ${document.courseName}",
              color = Color.Black,
              fontSize = 11.sp
            )
          }

          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("close_viewer_btn")
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Closes internal viewer",
              tint = Color.Black
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFF5F5F5))
            .border(1.dp, Color.Black, RoundedCornerShape(8.dp))
            .padding(12.dp)
        ) {
          when (document.fileType.lowercase()) {
            "photo" -> {
              Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
              ) {
                Text(
                  text = "[ Interactive Lab Blueprint Canvas ]",
                  color = Color.Black,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))

                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color.White, RoundedCornerShape(8.dp))
                    .border(1.dp, Color.Black.copy(0.3f), RoundedCornerShape(8.dp))
                ) {
                  Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height

                    // Connect blueprint nodes
                    drawLine(color = Color.Gray, start = Offset(width / 2f, 40f), end = Offset(width / 3f, height / 2f), strokeWidth = 3f)
                    drawLine(color = Color.Gray, start = Offset(width / 2f, 40f), end = Offset(2 * width / 3f, height / 2f), strokeWidth = 3f)
                    drawLine(color = Color.Gray, start = Offset(width / 3f, height / 2f), end = Offset(width / 6f, 4 * height / 5f), strokeWidth = 3f)
                    drawLine(color = Color.Gray, start = Offset(width / 3f, height / 2f), end = Offset(width / 2f, 4 * height / 5f), strokeWidth = 3f)

                    drawCircle(color = Color.Black, radius = 30f, center = Offset(width / 2f, 40f))
                    drawCircle(color = Color.DarkGray, radius = 25f, center = Offset(width / 3f, height / 2f))
                    drawCircle(color = Color.DarkGray, radius = 25f, center = Offset(2 * width / 3f, height / 2f))
                    drawCircle(color = Color.LightGray, radius = 20f, center = Offset(width / 6f, 4 * height / 5f))
                    drawCircle(color = Color.LightGray, radius = 20f, center = Offset(width / 2f, 4 * height / 5f))

                    drawRect(
                      color = Color.LightGray,
                      size = size,
                      style = Stroke(
                        width = 1f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                      )
                    )
                  }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                  text = document.description,
                  color = Color.Black,
                  fontSize = 12.sp,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.padding(horizontal = 12.dp)
                )
              }
            }
            else -> {
              Column(
                modifier = Modifier.fillMaxSize()
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFECEFF1), RoundedCornerShape(4.dp))
                    .border(0.5.dp, Color.Black.copy(0.15f), RoundedCornerShape(4.dp))
                    .padding(8.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = if (document.fileType.lowercase() == "pdf") "PDF Handout (Page $currentPage/$totalPages)" else "Presentation Slides (Slide $currentPage/$totalPages)",
                    color = Color.Black,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                  )
                  Icon(
                    imageVector = if (document.fileType.lowercase() == "pdf") Icons.Default.Book else Icons.Default.Code,
                    contentDescription = "",
                    tint = Color.Black,
                    modifier = Modifier.size(16.dp)
                  )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                  modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(6.dp))
                    .border(0.5.dp, Color.Black.copy(0.15f), RoundedCornerShape(6.dp))
                    .padding(10.dp)
                ) {
                  Column(
                    modifier = Modifier
                      .fillMaxSize()
                      .verticalScroll(rememberScrollState())
                  ) {
                    if (document.contentNote.isNotBlank()) {
                      Text(
                        text = document.contentNote,
                        color = Color.Black,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 16.sp
                      )
                    } else {
                      Text(
                        text = "--- WORK DATA NOTATIONS ---\n\n" +
                               "Selected Handout: ${document.title}\n\n" +
                               "Subject content is configured locally and stored correctly.\n" +
                               "Reference Size: ${document.sizeKB} KB\n" +
                               "Timestamp: ${document.timestamp}\n\n" +
                               "--- Page End $currentPage ---",
                        color = Color.Black,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                      )
                    }
                  }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  Button(
                    onClick = { if (currentPage > 1) currentPage-- },
                    enabled = currentPage > 1,
                    colors = ButtonDefaults.buttonColors(
                      containerColor = Color(0xFFECEFF1),
                      contentColor = Color.Black,
                      disabledContainerColor = Color(0xFFF5F5F5),
                      disabledContentColor = Color.LightGray
                    ),
                    modifier = Modifier.weight(1f).border(0.5.dp, Color.Black, RoundedCornerShape(100.dp))
                  ) {
                    Text("Previous", fontSize = 12.sp)
                  }

                  Button(
                    onClick = { if (currentPage < totalPages) currentPage++ },
                    enabled = currentPage < totalPages,
                    colors = ButtonDefaults.buttonColors(
                      containerColor = Color(0xFFECEFF1),
                      contentColor = Color.Black,
                      disabledContainerColor = Color(0xFFF5F5F5),
                      disabledContentColor = Color.LightGray
                    ),
                    modifier = Modifier.weight(1f).border(0.5.dp, Color.Black, RoundedCornerShape(100.dp))
                  ) {
                    Text("Next", fontSize = 12.sp)
                  }
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Info,
              contentDescription = "",
              tint = Color.Black,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Offline study mode",
              fontSize = 11.sp,
              color = Color.Black
            )
          }

          TextButton(onClick = onDismiss) {
            Text("Done", color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
fun AddNewDocumentDialog(
  currentSemester: Int,
  onDismiss: () -> Unit,
  onSave: (String, String, String, String, String, Boolean) -> Unit
) {
  var title by remember { mutableStateOf("") }
  var courseName by remember { mutableStateOf("Intro to AI") }
  var fileType by remember { mutableStateOf("pdf") }
  var description by remember { mutableStateOf("") }
  var docNote by remember { mutableStateOf("") }
  var cloudSyncOn by remember { mutableStateOf(false) }

  val coursesList = listOf(
    "Intro to AI",
    "Data Structures & Algorithms",
    "Object Oriented Programming",
    "Discrete Structures",
    "Multivariable Calculus"
  )

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = Color.White,
      modifier = Modifier
        .widthIn(max = 520.dp) // Bound width on PC/Desktop monitors
        .fillMaxWidth()
        .wrapContentHeight()
    ) {
      Column(
        modifier = Modifier
          .padding(18.dp)
          .verticalScroll(rememberScrollState())
      ) {
        Text(
          text = "Catalog New Document",
          fontSize = 18.sp,
          fontWeight = FontWeight.Bold,
          color = Color.Black
        )
        Text(
          text = "Storing inside Folder: Semester $currentSemester",
          fontSize = 11.sp,
          color = Color.Black,
          modifier = Modifier.padding(bottom = 12.dp)
        )

        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Document Title (e.g., Matrix Lecture 4)") },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("add_doc_title_field"),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.Black,
            unfocusedBorderColor = Color.LightGray
          )
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(text = "Select Course/Subject", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Spacer(modifier = Modifier.height(4.dp))
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          items(coursesList) { course ->
            val isSelected = courseName == course
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (isSelected) Color(0xFFB3E5FC) else Color(0xFFECEFF1))
                .border(
                  width = 1.dp,
                  color = if (isSelected) Color.Black else Color.Transparent,
                  shape = RoundedCornerShape(8.dp)
                )
                .clickable { courseName = course }
                .padding(vertical = 6.dp, horizontal = 12.dp)
            ) {
              Text(
                text = course,
                fontSize = 11.sp,
                color = Color.Black,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(text = "Select Format", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Spacer(modifier = Modifier.height(4.dp))
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          val types = listOf("pdf", "ppt", "photo")
          types.forEach { type ->
            val isSelected = fileType == type
            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(if (isSelected) Color(0xFFB3E5FC) else Color(0xFFECEFF1))
                .border(
                  width = 1.dp,
                  color = if (isSelected) Color.Black else Color.Transparent,
                  shape = RoundedCornerShape(8.dp)
                )
                .clickable { fileType = type }
                .padding(vertical = 8.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = type.uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = description,
          onValueChange = { description = it },
          label = { Text("Brief highlights or description") },
          modifier = Modifier.fillMaxWidth(),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.Black
          )
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = docNote,
          onValueChange = { docNote = it },
          label = { Text("Lecture notes, code or cheat-sheet") },
          modifier = Modifier
            .fillMaxWidth()
            .height(110.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.Black
          ),
          maxLines = 6
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFECEFF1))
            .clickable { cloudSyncOn = !cloudSyncOn }
            .padding(10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.CloudSync,
              contentDescription = "",
              tint = Color.Black,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Auto-Sync directly to Cloud Backup", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }
          Box(
            modifier = Modifier
              .size(14.dp)
              .border(1.2.dp, Color.Black, CircleShape)
              .background(if (cloudSyncOn) Color.Black else Color.Transparent, CircleShape)
          )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End
        ) {
          TextButton(onClick = onDismiss) {
            Text("Cancel", color = Color.Black, fontWeight = FontWeight.SemiBold)
          }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = {
              if (title.isNotBlank()) {
                onSave(title, courseName, fileType, description, docNote, cloudSyncOn)
              } else {
                onSave("Untitled Handout", courseName, fileType, description, docNote, cloudSyncOn)
              }
            },
            colors = ButtonDefaults.buttonColors(
              containerColor = Color(0xFFECEFF1),
              contentColor = Color.Black
            ),
            modifier = Modifier.border(0.5.dp, Color.Black, RoundedCornerShape(100.dp))
          ) {
            Text("Catalog")
          }
        }
      }
    }
  }
}
