package com.music.bitchord.ui.screens

import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import coil3.compose.AsyncImage
import com.music.bitchord.ui.screens.LocalMidnightGlassSettings
import com.music.bitchord.ui.screens.MidnightGlass

/** Shows a developer credit popup with iOS-style spring animation.
 *  Displayed on top of the current screen when the midnight glass theme is active.
 */
@Composable
fun DeveloperCreditPopup(showPopup: Boolean) {
    // Card content
    Column(
        modifier = Modifier.padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Developer portrait
        AsyncImage(
            model = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAABFIAAAJuCAIAAAAcsLGxAAAAA3NCSVQICAjb4U/gAAAdP3pUWHRSYXcgcHJvZmlsZSB0eXBlIEFQUDEAAGiBtZpZbjU5coXfexVeAhlkBMnlcDQMGLbh/T/4OylVuavR8JtLKEn/1b2ZzBjOEOTf/vX+x/3vf9v/8l///Z/v3/79/u1f+C9i1L/VUYfNlFJPP/+VlLKlrJ98//nv92fJ/Gb80n7/bT8/Y/SW6t+9b/783L/XdN4RJXLj/58P6Nv4uU7947bF+OIaM/2zeyct8u/u4fb7yfLX1+Omn1X5X1+fv2uyNKveYb+v9z+e+4/Hj7BvLaOMiPCSokYuXjLfc9SS/u+v35v83Nf+9/lcV+y/r/31ufOfn/sjNuUf4h+/oZi84v/7eo6f3/L6h9fvz2/W/+E69mdM7e9jY7/X4dW/vM4v4+9jU/ufn/+n/37v9Pfu90KdNait+P6R/3xX/n3f4tNambO++n0Vfv/5zb+vIEqbqmy/Xy8tvkbaOaeXjS/91H9Kzc6NnzXP7N9rnT93/nX4et9Xyc3Mqlm+Vnn/5bX750ry713bd9/LfXu6vKdyrZrv///Xe1vhyepDBe3rgmzKmJ6UPOo776pfvn+yVb7Y/pmtv/ynCFaepX/vsp9PlvFTGF9dFH76l/HKe3+u9kd1KCtEUlhApwSdT3wJn8KrfrBGeLlYz15t5kzTuIUtJcJONu+27KXf9c7vyn+s9p+v97vjt7JIv5+znvNvVVJQv6v2f/j8DyIpOlVrLflnlazeI1v5WSlFoKoTBuzf51RU9alUHtEucVaLO/e8OS2eyfPxHXu2sFMfxcxl9vV2nvO8q/iLs1/ay+qpI/dnvdvIdfo6Vl+hTHnrsX2Sn2iTfugDDEi81Cw7rVl3HA+rs1s7e+xor7LQ2Wev80af5tP7aXvVM7dq1mZZr7wyjqlALvXdR9mjFJYyooe+rTmjzjFiukep7XTT071DvoYKbd5RJu1U2huKOAtqvbzR8myLR9rtlLPWXLf4SP3RHufQQtfvqHfNyHWlueoqadT8ttX+uFSZ4Y9ScH8t1zvmzNHtlnyisMBmtRk80SLurTFrPY01njXrcC+nEsp7FY41uGJqrxzQfOZxJ+t71sr1Mm7jKvvy19cPl2kqtOj5+isErNVyBxlure1HTY5IZZUyyX/Joz/WcmfPtVAsTjTmtRHnlL2J5fRaFhdJTUnZfXPLM9ts4E0Qisp7Yy7v13sQ4NKjDW9R1uFPdyt8Br3sEmSrrZi9DSqILCr7cxr4NYC1vOL6WO8Je2prs9hV0CmVe46dk/PYtVolQKR2pFW91End1Kx67XoY/hCn3kNWsm23TY2+3sFAolyil12bcO+uTCqHkU47xeuJVUkVFcUTOMycKD24hE9rPXEAcCf1znvfeBQiRdwJDYhIu+1GYILFz22TesyHrE3QNQEFO6vybvazF/d/XVAWF2i7pO5tEkV3hM2rRwsy6HXQVqPFs/Ha+WLCjxpvNk97ePey+xt9LfJIYPvgvkEkRn316kF89OO1Ll7ri/JdLJpE8c1K5rOLmvUyO0/qvL/kOfJiASDRWds6S3uN4llvE5PeNpnSdSkqAGGMk97kHzS0cd1HMbKq0cdh2Y0CGEKG9BYdQrWAGRVo3HvnXapRxYr9u7RC9k31GM0zd+ZnXnwYDCKssRtwPREGMNI4dNy0NwjzbYCIK1jHBqvUc3Bdp9Lhrz2Hx4WwOvx36XRvA5CqnaKM+fqkZ8OpZhuHMqy7snLQK7jnvZt7VTHh4gamXiPbp1mbq9tZPAldQG07n+4wtfTGLo28iJdr59MSWega1Z3D1u1d9Uvh25qvmIdHJbhrUt2knPZo6STlrsTLQ7dFY+xGESR6O7V+G/Wx6AMHHygPr/2uWkeDUihNQdZZHZ63TEar06uUyebai4XwmXSCr3PVVjMAReD7pVjOorZS51xScpC0QVGn3/P0wdS03tN8UfHr0kK2QG+QDDLYDZhHg+yGIoTlCHyPwl9QOf3Bfl0AloGcRh1b3qrjLeyLtin9RaLeGbGAwMmCrvWgBN0oKeoYTBudElumIKM8wNcGlADX+9JrO/c55ljLn73jpGCC9FNNRk3fDi323i/XEXyV8/YKS7ddoM/7y9yxxbqnHWhRfVX2nWXMWgD/MrktVzBQFk3Q0jwgS+LGJB8mB8fHNTphVqUVSCNT81sJCNBg5FuJDOqMBZzl4rbmNXdS0ympfUDsfFENd6qroFZ72eeZt5molvaEqACFscgoaA9ooyEalBv5dcIuFp+9tPno5JpjDSHaNFq5Tri4gN2U6940z6c8qF5A8tHrfnsfY5Ec7pX6SeVKB6FqMgngX2j7SjZAI+AZyAbUwDAYmrvlfvcivzxYnLxpQopOZqdvgLzDBE/1zPInXUezO8hFCanMcCJUCVqCNFBbW9IhAY40qD2USlDI46wLM7Z1p9qbxYKgEp2qfhW6qng833VBfh00yxsnBLB/PM6foHuVBmvmNlx8nhwHqs7P50q9ttpQluLTYWc8IJG+zVJqhCNTgI+HBbspn1i7PLWAH6eXYMWjKqZFrHmj5A88FCnIC33KCsj1NOO2pB7xDARzO7RGmkOi68IFrqLc/BnZ1eWAaJT0wFiqc7DYyYq6MCwhvdBOtuB44AY5QcOMnaAM0Jk8L5KGSlntzCK1cHID1iD9bh9RWhItQYZoskR/GebjkbXV/W1iQSB5M7hIlNZDyKmMfVD0QZZLcxTeRajC6WjdDXUWinvm2soXsgn9WAj0LsIPtgYbM2ApQEZfAO0wRVBh8A7sAbJ3VEPdtywCi06BYcnEvERThArs0UwXqJqUdowck9yyEgHbKk9q7cV3J2JCMkADlIGPVzcI7atDWZXKEWuAF/FdlXfCJGgPwkzptmgX3dcLkpRGa89JBXGl3Kh",
            contentDescription = null,
            modifier = Modifier.size(120.dp).clip(RoundedCornerShape(20.dp))
        )

        Spacer(Modifier.height(24.dp))

        // Developer info
        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "VIDESH KARMAKAR",
                style = MaterialTheme.typography.titleMedium,
                color = MidnightGlass.White,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Thank you for being a part of this journey. Your support motivates me to do even better!",
                style = MaterialTheme.typography.bodyMedium,
                color = MidnightGlass.Subtitle
            )

            Spacer(Modifier.height(24.dp))

            // Social links row
            Row(
                modifier = Modifier.width(340.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Website link
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .then(if (LocalMidnightGlassSettings.current) Modifier.background(MidnightGlass.White.copy(alpha = 0.1f)) else Modifier)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "Website",
                        style = MaterialTheme.typography.bodySmall,
                        color = MidnightGlass.Subtitle,
                        modifier = Modifier.clickable { /* open website */ }
                    )
                }

                Spacer(Modifier.width(16.dp))

                // Spotify link
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .then(if (LocalMidnightGlassSettings.current) Modifier.background(MidnightGlass.White.copy(alpha = 0.1f)) else Modifier)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "Spotify",
                        style = MaterialTheme.typography.bodySmall,
                        color = MidnightGlass.Subtitle,
                        modifier = Modifier.clickable { /* open spotify */ }
                    )
                }

                Spacer(Modifier.width(16.dp))

                // Instagram link
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .then(if (LocalMidnightGlassSettings.current) Modifier.background(MidnightGlass.White.copy(alpha = 0.1f)) else Modifier)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "Instagram",
                        style = MaterialTheme.typography.bodySmall,
                        color = MidnightGlass.Subtitle,
                        modifier = Modifier.clickable { /* open instagram */ }
                    )
                }

                Spacer(Modifier.width(16.dp))

                // YouTube link
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .then(if (LocalMidnightGlassSettings.current) Modifier.background(MidnightGlass.White.copy(alpha = 0.1f)) else Modifier)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "YouTube",
                        style = MaterialTheme.typography.bodySmall,
                        color = MidnightGlass.Subtitle,
                        modifier = Modifier.clickable { /* open youtube */ }
                    )
                }

                Spacer(Modifier.width(16.dp))

                // Facebook link
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .then(if (LocalMidnightGlassSettings.current) Modifier.background(MidnightGlass.White.copy(alpha = 0.1f)) else Modifier)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "Facebook",
                        style = MaterialTheme.typography.bodySmall,
                        color = MidnightGlass.Subtitle,
                        modifier = Modifier.clickable { /* open facebook */ }
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            // Close button
            Box(
                modifier = Modifier
                    .width(80.dp)
                    .height(36.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .then(if (LocalMidnightGlassSettings.current) Modifier.background(MidnightGlass.CardFill) else Modifier)
                    .border(1.dp, MidnightGlass.CardBorder, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Close",
                    style = MaterialTheme.typography.labelMedium,
                    color = MidnightGlass.White,
                    modifier = Modifier.clickable {
                        // close popup
                    }
                )
            }
        }
    }
}