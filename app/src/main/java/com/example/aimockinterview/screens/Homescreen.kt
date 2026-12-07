package com.example.aimockinterview.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aimockinterview.R
import com.example.aimockinterview.ui.theme.AIMockInterviewTheme

@Composable
fun HomeScreen(
    onStartInterview: (role: String, difficulty: String) -> Unit,
    onLogout: () -> Unit = {}
) {
    var selectedRole by remember { mutableStateOf("Android") }
    var selectedDifficulty by remember { mutableStateOf("Easy") }

    val difficulties = listOf("Easy", "Medium", "Hard")
    val roadmapList = listOf(
        "Android", "Frontend", "Backend", "Full Stack", "DevOps", "DevSecOps",
        "Data Analyst", "AI Engineer", "Data Scientist", "Data Engineer",
        "Machine Learning", "PostgreSQL", "iOS", "Blockchain",
        "QA", "Software Architect", "Cyber Security", "UX Design",
        "Product Manager", "Engineering Manager"
    )

    // 1. Professional Code-Based Background Box
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0F19)) // Very dark premium navy base
    ) {
        // 2. Subtle, elegant glowing orbs to give it depth
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Top right subtle cyan glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF0072FF).copy(alpha = 0.15f), Color.Transparent),
                    center = Offset(size.width * 0.9f, size.height * 0.1f),
                    radius = size.width * 0.8f
                )
            )
            // Bottom left subtle purple glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF6F4BFF).copy(alpha = 0.15f), Color.Transparent),
                    center = Offset(size.width * 0.1f, size.height * 0.9f),
                    radius = size.width * 0.8f
                )
            )
        }

        // Scrollable Column to prevent UI cutoff on smaller screens
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 48.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Top
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Welcome back,",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 18.sp,
                    fontFamily = FontFamily.SansSerif
                )
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .clickable { onLogout() }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Logout",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "AI Mock ",
                    color = Color.White,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Serif
                )
                Text(
                    text = "Interview",
                    style = TextStyle(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF00C6FF), Color(0xFF0072FF))
                        ),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black
                    ),
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Practice smarter. Get better. Crack confidently.",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(36.dp))

            SectionTitle(title = "Choose Interview Role")
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(roadmapList) { item ->
                    InterviewRoleCard(
                        title = item,
                        isSelected = selectedRole == item,
                        onClick = { selectedRole = item }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            SectionTitle(title = "Select Difficulty")
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(difficulties) { item ->
                    InterviewRoleCard(
                        title = item,
                        isSelected = selectedDifficulty == item,
                        onClick = { selectedDifficulty = item }
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
            InfoCard()
            Spacer(modifier = Modifier.height(40.dp))

            StartInterviewButton {
                onStartInterview(selectedRole, selectedDifficulty.lowercase())
            }
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        color = Color.White,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp
    )
}

@Composable
fun InterviewRoleCard(
    title: String,
    isSelected: Boolean = false,
    onClick: () -> Unit = {}
) {
    // Smooth transition for color changes
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFF0072FF).copy(alpha = 0.25f) else Color.White.copy(alpha = 0.05f),
        animationSpec = tween(300)
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFF00C6FF) else Color.White.copy(alpha = 0.15f),
        animationSpec = tween(300)
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color.White.copy(alpha = 0.6f),
        animationSpec = tween(300)
    )

    Box(
        modifier = Modifier
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = textColor,
            textAlign = TextAlign.Center,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 15.sp
        )
    }
}

@Composable
fun StartInterviewButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = Color(0xFF00C6FF)),
        contentPadding = PaddingValues(),
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF00C6FF), Color(0xFF0072FF))
                    ),
                    shape = RoundedCornerShape(20.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Start Interview",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_forward), // Make sure this exists in res/drawable!
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun InfoCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(24.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF1E1E2E).copy(alpha = 0.8f),
                        Color(0xFF2D2B55).copy(alpha = 0.8f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(1000f, 600f)
                )
            )
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "What to expect",
                style = TextStyle(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF00C6FF), Color(0xFF0072FF))
                    ),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
            )
            Spacer(Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                FeatureItem(
                    icon = R.drawable._1,
                    title = "AI Generated\nQuestions",
                    modifier = Modifier.weight(1f)
                )
                FeatureItem(
                    icon = R.drawable._2,
                    title = "Answer by Text\nor Voice",
                    modifier = Modifier.weight(1f)
                )
                FeatureItem(
                    icon = R.drawable._3,
                    title = "Get Feedback\n& Score",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun FeatureItem(
    @DrawableRes icon: Int,
    title: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // Modern circular background for icons
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = icon),
                contentDescription = title,
                modifier = Modifier.size(68.dp),
                contentScale = ContentScale.FillWidth
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, device = "id:pixel_7")
@Composable
fun HomeScreenPreview() {
    AIMockInterviewTheme {
        HomeScreen(
            onStartInterview = { _, _ -> },
            onLogout = {}
        )
    }
}