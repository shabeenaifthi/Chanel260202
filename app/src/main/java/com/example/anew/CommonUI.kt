package com.example.anew

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ChanelFooter() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .padding(top = 60.dp, bottom = 40.dp, start = 24.dp, end = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "CHANEL",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 6.sp,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(40.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            FooterLink("FASHION")
            FooterLink("FRAGRANCE")
            FooterLink("MAKEUP")
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            FooterLink("WATCHES")
            FooterLink("JEWELRY")
            FooterLink("SKINCARE")
        }

        Spacer(modifier = Modifier.height(60.dp))
        
        HorizontalDivider(color = Color.White.copy(alpha = 0.2f), thickness = 0.5.dp)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = "EXPLORE CHANEL.COM",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Light,
            letterSpacing = 2.sp
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "© CHANEL 2024",
            color = Color.Gray,
            fontSize = 10.sp,
            letterSpacing = 1.sp
        )
    }
}

@Composable
private fun FooterLink(text: String) {
    Text(
        text = text,
        color = Color.LightGray,
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 1.sp
    )
}
