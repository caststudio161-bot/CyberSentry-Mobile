package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberEmerald
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberObsidian
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberTextMuted
import com.example.ui.theme.CyberTextPrimary
import com.example.ui.theme.CyberTextSecondary
import com.example.ui.theme.CyberViolet
import kotlinx.coroutines.launch

private const val MARKET_WEBSHOP_URL = "https://webshop.net-syncpower.com"

private val MarketRed = Color(0xFFDC2626)
private val MarketPurple = Color(0xFF9333EA)
private val MarketPink = Color(0xFFEC4899)
private val MarketGold = Color(0xFFFACC15)

private data class MarketStat(val value: String, val label: String)

private data class MarketFeature(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val bullets: List<String>
)

private data class MarketPlan(
    val title: String,
    val subtitle: String,
    val bullets: List<String>,
    val isPopular: Boolean = false
)

private data class MarketTestimonial(
    val initial: String,
    val quote: String,
    val author: String,
    val role: String
)

private data class MarketFaqItem(
    val id: String,
    val question: String,
    val answer: String
)

private fun openExternalMarketUrl(context: Context, url: String) {
    val parsed = runCatching { Uri.parse(url) }.getOrNull()
    if (parsed == null || (parsed.scheme != "https" && parsed.scheme != "http")) {
        Toast.makeText(context, "Invalid marketplace URL", Toast.LENGTH_SHORT).show()
        return
    }
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, parsed))
    }.onFailure {
        Toast.makeText(context, "Unable to open browser", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun CyberSentryMarketScreen(
    isDesktopLayout: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val expandedFaq = remember { mutableStateMapOf<String, Boolean>() }

    val stats = remember {
        listOf(
            MarketStat("10K+", "Happy Customers"),
            MarketStat("99.9%", "Uptime"),
            MarketStat("24/7", "Support"),
            MarketStat("50+", "Countries")
        )
    }

    val features = remember {
        listOf(
            MarketFeature(
                icon = Icons.Filled.Shield,
                title = "Secure Solutions",
                description = "Protect data with top security features.",
                bullets = listOf("Easy to set up and use", "Works on all devices")
            ),
            MarketFeature(
                icon = Icons.Filled.Bolt,
                title = "Fast Setup",
                description = "Deploy tools swiftly and efficiently.",
                bullets = listOf("Easy to set up and use", "Works on all devices")
            ),
            MarketFeature(
                icon = Icons.Filled.BarChart,
                title = "Boost Performance",
                description = "Enhance your business's productivity.",
                bullets = listOf("Easy to set up and use", "Works on all devices")
            ),
            MarketFeature(
                icon = Icons.Filled.Public,
                title = "Global Access",
                description = "Reach customers worldwide effortlessly.",
                bullets = listOf("Easy to set up and use", "Works on all devices")
            )
        )
    }

    val plans = remember {
        listOf(
            MarketPlan(
                title = "AI Content Engine",
                subtitle = "Generate effective content quickly.",
                bullets = listOf(
                    "Content Automation",
                    "SEO Optimization",
                    "Plagiarism Detection",
                    "Multi-language Support"
                )
            ),
            MarketPlan(
                title = "Social Media Growth",
                subtitle = "Expand your brand effortlessly.",
                bullets = listOf(
                    "Targeted Campaigns",
                    "Engagement Analytics",
                    "Growth Strategies",
                    "Influencer Connections",
                    "Automated Posting"
                ),
                isPopular = true
            ),
            MarketPlan(
                title = "Cloud Storage",
                subtitle = "Reliable, secure data storage.",
                bullets = listOf(
                    "Large Capacity",
                    "Data Encryption",
                    "Easy Sharing",
                    "Remote Access",
                    "File Synchronization",
                    "Advanced Security"
                )
            )
        )
    }

    val testimonials = remember {
        listOf(
            MarketTestimonial(
                initial = "J",
                quote = "\"Using AI Content Engine, our content production doubled with improved quality.\"",
                author = "John D.",
                role = "Content Manager"
            ),
            MarketTestimonial(
                initial = "S",
                quote = "\"Social Media Growth tools helped us significantly increase our online presence.\"",
                author = "Sarah P.",
                role = "Marketing Director"
            ),
            MarketTestimonial(
                initial = "M",
                quote = "\"Cloud Storage keeps our data secure and accessible anywhere.\"",
                author = "Mike W.",
                role = "IT Specialist"
            )
        )
    }

    val faqs = remember {
        listOf(
            MarketFaqItem(
                id = "faq-0",
                question = "How secure is the cloud storage?",
                answer = "Our cloud storage uses advanced encryption and security protocols to protect your data."
            ),
            MarketFaqItem(
                id = "faq-1",
                question = "Can AI Content Engine integrate with my CMS?",
                answer = "Yes, it seamlessly integrates with popular CMS platforms for smooth operation."
            ),
            MarketFaqItem(
                id = "faq-2",
                question = "How often are the AI tools updated?",
                answer = "Our AI tools receive regular updates to incorporate the latest technological advancements."
            ),
            MarketFaqItem(
                id = "faq-3",
                question = "What support is available?",
                answer = "We offer 24/7 support to assist you with any queries or issues."
            )
        )
    }

    val marketGradient = remember {
        Brush.linearGradient(colors = listOf(MarketRed, MarketPurple, MarketPink))
    }
    val ctaGradient = remember {
        Brush.horizontalGradient(colors = listOf(MarketRed, MarketPurple))
    }

    // Indices inside LazyColumn for quick jump navigation
    val featuresIndex = 3
    val pricingIndex = 8
    val faqIndex = if (isDesktopLayout) 11 else 13

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .background(CyberObsidian)
            .testTag("cybersentry_market_screen"),
        contentPadding = PaddingValues(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 0. Market Header Strip (Logo + Quick Jump Links)
        item {
            Surface(
                color = CyberMidnight.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, CyberBorder.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 1120.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.cybersentry_market_logo),
                            contentDescription = "CyberSentry Market logo",
                            modifier = Modifier
                                .height(46.dp)
                                .widthIn(max = 175.dp),
                            contentScale = ContentScale.Fit
                        )
                        MarketGradientButton(
                            label = "Get Started",
                            gradient = ctaGradient,
                            compact = true,
                            testTag = "market_nav_get_started",
                            onClick = { openExternalMarketUrl(context, MARKET_WEBSHOP_URL) }
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 1120.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            MarketNavChip(
                                label = "Features",
                                testTag = "market_jump_features",
                                onClick = { scope.launch { listState.animateScrollToItem(featuresIndex) } }
                            )
                        }
                        item {
                            MarketNavChip(
                                label = "Pricing",
                                testTag = "market_jump_pricing",
                                onClick = { scope.launch { listState.animateScrollToItem(pricingIndex) } }
                            )
                        }
                        item {
                            MarketNavChip(
                                label = "FAQ",
                                testTag = "market_jump_faq",
                                onClick = { scope.launch { listState.animateScrollToItem(faqIndex) } }
                            )
                        }
                        item {
                            MarketNavChip(
                                label = "Products",
                                testTag = "market_jump_products",
                                onClick = { openExternalMarketUrl(context, MARKET_WEBSHOP_URL) }
                            )
                        }
                    }
                }
            }
        }

        // 1. Hero Section
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                CyberObsidian,
                                MarketPurple.copy(alpha = 0.14f),
                                CyberObsidian
                            )
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = if (isDesktopLayout) 44.dp else 28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 820.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.cybersentry_market_logo),
                        contentDescription = "CyberSentry Market",
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = if (isDesktopLayout) 380.dp else 290.dp)
                            .heightIn(max = if (isDesktopLayout) 180.dp else 150.dp),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(marketGradient)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Trusted by 10,000+ customers",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Empower Your Business Now",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = if (isDesktopLayout) 44.sp else 32.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = if (isDesktopLayout) 50.sp else 38.sp
                        ),
                        color = CyberTextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Explore essential tools for growth and security in one marketplace.",
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                        color = CyberTextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(max = 580.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    if (isDesktopLayout) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MarketGradientButton(
                                label = "Get Started",
                                gradient = ctaGradient,
                                showArrow = true,
                                testTag = "market_hero_get_started",
                                onClick = { openExternalMarketUrl(context, MARKET_WEBSHOP_URL) }
                            )
                            OutlinedButton(
                                onClick = { scope.launch { listState.animateScrollToItem(featuresIndex) } },
                                border = BorderStroke(1.dp, CyberBorder),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberTextPrimary),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("market_hero_learn_more")
                            ) {
                                Text("Learn More", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 8.dp))
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            MarketGradientButton(
                                label = "Get Started",
                                gradient = ctaGradient,
                                showArrow = true,
                                fullWidth = true,
                                testTag = "market_hero_get_started",
                                onClick = { openExternalMarketUrl(context, MARKET_WEBSHOP_URL) }
                            )
                            OutlinedButton(
                                onClick = { scope.launch { listState.animateScrollToItem(featuresIndex) } },
                                border = BorderStroke(1.dp, CyberBorder),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberTextPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("market_hero_learn_more")
                            ) {
                                Text("Learn More", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(26.dp))
                    Text(
                        text = "Trusted by teams at",
                        color = CyberTextMuted,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("Acme Inc", "GlobalTech", "StartupXYZ").forEach { brand ->
                            Text(
                                text = brand,
                                color = CyberTextSecondary.copy(alpha = 0.72f),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }

        // 2. Stats Strip
        item {
            Surface(
                color = Color.Black,
                border = BorderStroke(1.dp, CyberBorder.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isDesktopLayout) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 1040.dp)
                            .padding(vertical = 24.dp, horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        stats.forEach { stat ->
                            StatColumn(stat)
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp, horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            StatColumn(stats[0], Modifier.weight(1f))
                            StatColumn(stats[1], Modifier.weight(1f))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            StatColumn(stats[2], Modifier.weight(1f))
                            StatColumn(stats[3], Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 3. Features Heading
        item {
            MarketSectionHeader(
                title = "Powerful Features",
                subtitle = "Everything you need to succeed"
            )
        }

        // 4..7. Features List
        items(features) { feature ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                FeatureMarketCard(
                    feature = feature,
                    iconGradient = marketGradient,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 1040.dp)
                )
            }
        }

        // 8. Pricing Heading
        item {
            MarketSectionHeader(
                badge = "Pricing",
                title = "Simple, transparent pricing",
                subtitle = "Choose the plan that works best for you. All plans include our core features."
            )
        }

        // 9..11. Pricing Plans
        if (isDesktopLayout) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 1100.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        plans.forEach { plan ->
                            PricingMarketCard(
                                plan = plan,
                                popularGradient = marketGradient,
                                ctaGradient = ctaGradient,
                                onGetStarted = { openExternalMarketUrl(context, MARKET_WEBSHOP_URL) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        } else {
            items(plans) { plan ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    PricingMarketCard(
                        plan = plan,
                        popularGradient = marketGradient,
                        ctaGradient = ctaGradient,
                        onGetStarted = { openExternalMarketUrl(context, MARKET_WEBSHOP_URL) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                    )
                }
            }
        }

        // 12. Testimonials Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MarketSectionHeader(
                    title = "Loved by thousands",
                    subtitle = "See what our customers have to say"
                )
                if (isDesktopLayout) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 1100.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        testimonials.forEach { item ->
                            TestimonialMarketCard(
                                testimonial = item,
                                avatarGradient = marketGradient,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        testimonials.forEach { item ->
                            TestimonialMarketCard(
                                testimonial = item,
                                avatarGradient = marketGradient,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // 13. FAQ Heading
        item {
            MarketSectionHeader(
                title = "Frequently Asked Questions",
                subtitle = "Everything you need to know about our products and services"
            )
        }

        // 14..17. FAQ Accordion
        items(faqs, key = { it.id }) { faq ->
            val isExpanded = expandedFaq[faq.id] == true
            val rotation by animateFloatAsState(
                targetValue = if (isExpanded) 180f else 0f,
                label = "faq_rotation"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CyberSurface),
                    border = BorderStroke(1.dp, CyberBorder.copy(alpha = if (isExpanded) 0.8f else 0.4f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clickable { expandedFaq[faq.id] = !isExpanded }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("market_${faq.id}_toggle"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = faq.question,
                                color = CyberTextPrimary,
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Filled.ExpandMore,
                                contentDescription = if (isExpanded) "Collapse answer" else "Expand answer",
                                tint = CyberTextSecondary,
                                modifier = Modifier.rotate(rotation)
                            )
                        }
                        AnimatedVisibility(visible = isExpanded) {
                            Text(
                                text = faq.answer,
                                color = CyberTextSecondary,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                            )
                        }
                    }
                }
            }
        }

        // 18. Final CTA + Footer
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MarketRed.copy(alpha = 0.16f),
                                MarketPurple.copy(alpha = 0.18f),
                                Color.Black
                            )
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 38.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Transform Your Business Today",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = CyberTextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Join thousands of satisfied customers worldwide.",
                        color = CyberTextSecondary,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                    Button(
                        onClick = { openExternalMarketUrl(context, MARKET_WEBSHOP_URL) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF0F172A)
                        ),
                        modifier = Modifier
                            .heightIn(min = 50.dp)
                            .testTag("market_footer_start_now")
                    ) {
                        Text("Start Now", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            HorizontalDivider(color = CyberBorder.copy(alpha = 0.35f))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black)
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Storefront,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "CYBERSENTRY MARKET",
                        color = CyberTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = 1.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "© 2026 CYBERSENTRY MARKET. All rights reserved.",
                    color = CyberTextMuted,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun MarketNavChip(
    label: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = CyberSurface,
        border = BorderStroke(1.dp, CyberBorder.copy(alpha = 0.45f)),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = CyberTextSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun MarketGradientButton(
    label: String,
    gradient: Brush,
    onClick: () -> Unit,
    testTag: String,
    showArrow: Boolean = false,
    compact: Boolean = false,
    fullWidth: Boolean = false
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
        modifier = Modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(gradient)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (compact) 16.dp else 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 13.sp else 15.sp
            )
            if (showArrow) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun StatColumn(stat: MarketStat, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = stat.value,
            color = CyberTextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stat.label,
            color = CyberTextSecondary,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun MarketSectionHeader(
    title: String,
    subtitle: String,
    badge: String? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 30.dp, bottom = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (badge != null) {
            Surface(
                shape = RoundedCornerShape(50),
                color = CyberSurface,
                border = BorderStroke(1.dp, CyberBorder.copy(alpha = 0.5f))
            ) {
                Text(
                    text = badge,
                    color = CyberTextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = CyberTextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            color = CyberTextSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 560.dp)
        )
    }
}

@Composable
private fun FeatureMarketCard(
    feature: MarketFeature,
    iconGradient: Brush,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        border = BorderStroke(1.dp, CyberBorder.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = feature.icon,
                    contentDescription = feature.title,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = feature.title,
                    color = CyberTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = feature.description,
                    color = CyberTextSecondary,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                feature.bullets.forEach { bullet ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = CyberEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(text = bullet, color = CyberTextSecondary, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PricingMarketCard(
    plan: MarketPlan,
    popularGradient: Brush,
    ctaGradient: Brush,
    onGetStarted: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        border = BorderStroke(
            width = if (plan.isPopular) 2.dp else 1.dp,
            color = if (plan.isPopular) MarketRed else CyberBorder.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (plan.isPopular) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(popularGradient)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "MOST POPULAR",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
            Text(
                text = plan.title,
                color = CyberTextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = plan.subtitle,
                color = CyberTextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = CyberBorder.copy(alpha = 0.35f))
            Spacer(modifier = Modifier.height(12.dp))
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                plan.bullets.forEach { feature ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = CyberEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(text = feature, color = CyberTextSecondary, fontSize = 14.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            MarketGradientButton(
                label = "Get Started",
                gradient = ctaGradient,
                fullWidth = true,
                testTag = "market_plan_${plan.title.lowercase().replace(" ", "_")}",
                onClick = onGetStarted
            )
        }
    }
}

@Composable
private fun TestimonialMarketCard(
    testimonial: MarketTestimonial,
    avatarGradient: Brush,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        border = BorderStroke(1.dp, CyberBorder.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(5) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = MarketGold,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = testimonial.quote,
                color = CyberTextPrimary,
                fontSize = 15.sp,
                lineHeight = 22.sp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(avatarGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = testimonial.initial,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
                Column {
                    Text(
                        text = testimonial.author,
                        color = CyberTextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = testimonial.role,
                        color = CyberTextMuted,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
