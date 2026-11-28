package com.example.curate

// Libraries and Compose components imported for UI, state, and layouts
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.curate.ui.theme.CurateTheme

// Simple data holder for pins saved from the feed to the profile
data class SavedPin(
    val imageRes: Int,
    val title: String,
    val creator: String
)

// MainActivity loads the Compose UI and runs it on the emulator/device
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CurateTheme {
                MainContainer()
            }
        }
    }
}

// MainContainer holds the overall UI layout, top/bottom bars, and active screen state
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContainer() {
    // Tracks which tab is selected (0 = Home feed, 1 = Profile)
    var selectedTab by remember { mutableIntStateOf(0) }
    // Stores pins saved by the user so ProfileScreen updates live
    val savedPins = remember { mutableStateListOf<SavedPin>() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (selectedTab == 0) "Curate Home" else "My Profile",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },
        bottomBar = {
            // Bottom navigation bar for switching between Home and Profile
            NavigationBar {
                NavigationBarItem(
                    icon = { Text("🏠") },
                    label = { Text("Home") },
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 }
                )
                NavigationBarItem(
                    icon = { Text("👤") },
                    label = { Text("Profile") },
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 }
                )
            }
        }
    ) { innerPadding ->
        // Container box where the selected screen is placed inside Scaffold padding
        Box(modifier = Modifier.padding(innerPadding)) {
            if (selectedTab == 0) {
                HomeFeedScreen(
                    savedPins = savedPins,
                    onSavePin = { pin ->
                        if (pin !in savedPins) {
                            savedPins.add(pin)
                        }
                    }
                )
            } else {
                ProfileScreen(savedPins = savedPins)
            }
        }
    }
}

// ==================== HOME FEED SCREEN ====================
// HomeFeedScreen loads images from res/drawable and arranges them in a staggered grid
@Composable
fun HomeFeedScreen(
    savedPins: List<SavedPin>,
    onSavePin: (SavedPin) -> Unit
) {
    // Drawable images from res/drawable used for the home feed pins
    val pinImages = listOf(
        R.drawable.pin1,
        R.drawable.pin2,
        R.drawable.pin3,
        R.drawable.pin4,
        R.drawable.pin5,
        R.drawable.pin6
    )

    // Two-column staggered grid for arranging pins in varied heights
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalItemSpacing = 8.dp
    ) {
        items(10) { index ->
            val pin = SavedPin(
                imageRes = pinImages[index % pinImages.size],
                title = "Aesthetic Idea #${index + 1}",
                creator = "Creator $index"
            )
            val isSaved = pin in savedPins

            PinCard(
                imageRes = pin.imageRes,
                title = pin.title,
                creator = pin.creator,
                isSaved = isSaved,
                onSaveClick = { onSavePin(pin) }
            )
        }
    }
}

// PinCard renders each pin inside its own card container with image, labels, and Save action
@Composable
fun PinCard(
    imageRes: Int = R.drawable.pin1,
    title: String,
    creator: String,
    isSaved: Boolean = false,
    onSaveClick: (() -> Unit)? = null
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Loads the drawable image onto the card
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (title.length % 2 == 0) 200.dp else 140.dp),
                contentScale = ContentScale.Crop
            )

            // Pin text details and save button
            Column(modifier = Modifier.padding(8.dp)) {
                Text(text = title, fontWeight = FontWeight.Bold, maxLines = 1)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = creator, style = MaterialTheme.typography.bodySmall)

                if (onSaveClick != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = onSaveClick,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text(
                            text = if (isSaved) "Saved" else "Save",
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

// ==================== PROFILE SCREEN ====================
// ProfileScreen shows a simple, lighthearted profile without follower/creator counters
@Composable
fun ProfileScreen(savedPins: List<SavedPin>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Simple profile badge
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "C", fontSize = 36.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(12.dp))

        // User name and handle
        Text(text = "Curate User", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(
            text = "@curate_official",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Heading for saved items
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            Text(text = "Saved Pins", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (savedPins.isEmpty()) {
            Text(
                text = "Tap Save on any pin in Home to see it here.",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            // Grid of pins saved from the Home feed
            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalItemSpacing = 8.dp
            ) {
                items(savedPins.size) { index ->
                    val pin = savedPins[index]
                    PinCard(
                        imageRes = pin.imageRes,
                        title = pin.title,
                        creator = pin.creator
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CurateAppPreview() {
    CurateTheme {
        MainContainer()
    }
}