package com.example.nammaskill

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.database.FirebaseDatabase
import java.util.concurrent.TimeUnit
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NammaSkillApp()
        }
    }
}

@Composable
fun NammaSkillApp() {
    var screen by remember { mutableStateOf("splash") }
    var selectedCourse by remember { mutableStateOf("") }

    when (screen) {
        "splash" -> SplashScreen { screen = "login" }
        "login" -> LoginScreen { screen = "home" }

        "home" -> HomeScreen(
            onFindCourses = { screen = "courses" },
            onNearbyCenters = { screen = "centers" },
            onSuccessStories = { screen = "stories" },
            onCheckStatus = { screen = "status" }
        )

        "courses" -> CourseScreen(
            onBack = { screen = "home" },
            onApply = { courseName ->
                selectedCourse = courseName
                screen = "apply"
            }
        )

        "apply" -> ApplyScreen(
            courseName = selectedCourse,
            onBack = { screen = "courses" },
            onSubmit = { screen = "success" }
        )

        "success" -> SuccessScreen(onHome = { screen = "home" })
        "centers" -> CentersScreen(onBack = { screen = "home" })
        "stories" -> SuccessStoriesScreen(onBack = { screen = "home" })
        "status" -> StatusScreen(onBack = { screen = "home" })
    }
}

fun screenBackground(): Brush {
    return Brush.verticalGradient(
        colors = listOf(
            Color(0xFFEAF3FF),
            Color(0xFFF8FBFF),
            Color.White
        )
    )
}

@Composable
fun AppLogo() {
    Image(
        painter = painterResource(id = R.drawable.logo),
        contentDescription = "NammaSkill Logo",
        modifier = Modifier.size(350.dp)
    )
}

@Composable
fun SplashScreen(onContinue: () -> Unit) {
    var startAnimation by remember { mutableStateOf(false) }

    val scaleAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.6f,
        animationSpec = tween(durationMillis = 1000),
        label = ""
    )

    val alphaAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1200),
        label = ""
    )

    LaunchedEffect(Unit) {
        startAnimation = true
        delay(2200)
        onContinue()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBackground())
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .scale(scaleAnim)
                .alpha(alphaAnim)
        ) {
            AppLogo()
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "NammaSkill",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E3A8A),
            modifier = Modifier.alpha(alphaAnim)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Learn • Practice • Grow",
            fontSize = 20.sp,
            color = Color.DarkGray,
            modifier = Modifier.alpha(alphaAnim)
        )
    }
}

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()

    var phoneNumber by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBackground())
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 35.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(10.dp))

        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo",
            modifier = Modifier.size(300.dp)
        )

        Spacer(modifier = Modifier.height(0.dp))

        Text(
            text = "Phone OTP Login",
            fontSize = 35.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF111827)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Enter your mobile number to continue",
            fontSize = 17.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it },
            label = { Text("Mobile Number") },
            leadingIcon = {
                Text("📞", fontSize = 20.sp)
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone
            ),
            shape = RoundedCornerShape(18.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (otpSent) {

            OutlinedTextField(
                value = otp,
                onValueChange = { otp = it },
                label = { Text("Enter OTP") },
                leadingIcon = {
                    Text("🔐", fontSize = 20.sp)
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                shape = RoundedCornerShape(18.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val credential = PhoneAuthProvider.getCredential(
                        verificationId,
                        otp
                    )

                    auth.signInWithCredential(credential)
                        .addOnSuccessListener {
                            onLoginSuccess()
                        }
                        .addOnFailureListener {
                            message = "Invalid OTP"
                        }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6D45C7)
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 10.dp
                )
            ) {
                Text(
                    "Verify OTP",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
            }

        } else {

            Button(
                onClick = {

                    val fullPhone =
                        if (phoneNumber.startsWith("+")) {
                            phoneNumber
                        } else {
                            "+91$phoneNumber"
                        }

                    val options = PhoneAuthOptions.newBuilder(auth)
                        .setPhoneNumber(fullPhone)
                        .setTimeout(60L, TimeUnit.SECONDS)
                        .setActivity(context as Activity)
                        .setCallbacks(
                            object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                                override fun onVerificationCompleted(
                                    credential: PhoneAuthCredential
                                ) {

                                    auth.signInWithCredential(credential)
                                        .addOnSuccessListener {
                                            onLoginSuccess()
                                        }
                                }

                                override fun onVerificationFailed(
                                    e: FirebaseException
                                ) {
                                    message = e.message ?: "OTP Failed"
                                }

                                override fun onCodeSent(
                                    id: String,
                                    token: PhoneAuthProvider.ForceResendingToken
                                ) {

                                    verificationId = id
                                    otpSent = true
                                    message = "OTP Sent Successfully"
                                }
                            }
                        )
                        .build()

                    PhoneAuthProvider.verifyPhoneNumber(options)
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),

                shape = RoundedCornerShape(20.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6D45C7)
                ),

                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 10.dp
                )

            ) {

                Text(
                    text = "✈  Send OTP",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Divider(
                modifier = Modifier.weight(1f),
                color = Color.LightGray
            )

            Text(
                text = "  OR  ",
                color = Color.Gray,
                fontSize = 16.sp
            )

            Divider(
                modifier = Modifier.weight(1f),
                color = Color.LightGray
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 10.dp
        ) {

            Row(
                modifier = Modifier.padding(22.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "🛡",
                    fontSize = 46.sp
                )

                Spacer(modifier = Modifier.width(18.dp))

                Column {

                    Text(
                        text = "Test Number",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "+91 9888888888",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6D45C7)
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "OTP: 123456",
                        fontSize = 20.sp,
                        color = Color(0xFF6D45C7)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        if (message.isNotEmpty()) {

            Text(
                text = message,
                color = Color.Gray,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun HomeScreen(
    onFindCourses: () -> Unit,
    onNearbyCenters: () -> Unit,
    onSuccessStories: () -> Unit,
    onCheckStatus: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBackground())
            .verticalScroll(rememberScrollState())
            .padding(25.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(35.dp))

        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = "Logo",
            modifier = Modifier.size(160.dp)
        )

        Spacer(modifier = Modifier.height(15.dp))

        Text(
            text = "NammaSkill",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E3A8A)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Learn • Practice • Grow",
            fontSize = 18.sp,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = onFindCourses,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),

            shape = RoundedCornerShape(18.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4F46E5)
            )
        ) {
            Text(
                "Find Courses",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        Button(
            onClick = onNearbyCenters,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),

            shape = RoundedCornerShape(18.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4F46E5)
            )
        ) {
            Text(
                "Nearby Centers",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        Button(
            onClick = onSuccessStories,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),

            shape = RoundedCornerShape(18.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4F46E5)
            )
        ) {
            Text(
                "Success Stories",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        Button(
            onClick = onCheckStatus,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),

            shape = RoundedCornerShape(18.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4F46E5)
            )
        ) {
            Text(
                "Check Application Status",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(45.dp))

        Text(
            text = "© 2026 NammaSkill",
            color = Color.Gray,
            fontSize = 14.sp
        )
    }
}
data class CourseData(
    val courseName: String,
    val duration: String,
    val location: String,
    val eligibility: String,
    val category: String
)

@Composable
fun CourseScreen(
    onBack: () -> Unit,
    onApply: (String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All") }

    val courses = listOf(
        CourseData("Electrician", "3 Months", "Bangalore", "SSLC Pass", "Electrician"),
        CourseData("Sewing", "2 Months", "Tumkur", "Any Qualification", "Sewing"),
        CourseData("Coding", "4 Months", "Mysore", "PUC / Degree", "Coding"),
        CourseData("Mobile Repair", "3 Months", "Mandya", "SSLC Pass", "Repair"),
        CourseData("Plumbing", "3 Months", "Bangalore", "SSLC Pass", "Repair"),
        CourseData("Tailoring", "2 Months", "Tumkur", "Any Qualification", "Sewing"),
        CourseData("AC Repair", "3 Months", "Mysore", "SSLC Pass", "Repair")
    )

    val filteredCourses = if (selectedCategory == "All") {
        courses
    } else {
        courses.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBackground())
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Available Courses", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(15.dp))

        Row {
            FilterChipButton("All", selectedCategory) { selectedCategory = "All" }
            FilterChipButton("Coding", selectedCategory) { selectedCategory = "Coding" }
        }

        Row {
            FilterChipButton("Electrician", selectedCategory) { selectedCategory = "Electrician" }
            FilterChipButton("Sewing", selectedCategory) { selectedCategory = "Sewing" }
        }

        Spacer(modifier = Modifier.height(15.dp))

        filteredCourses.forEach { course ->
            CourseCard(
                course.courseName,
                course.duration,
                course.location,
                course.eligibility,
                onApply
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = onBack, shape = RoundedCornerShape(14.dp)) {
            Text("Back to Home")
        }
    }
}

@Composable
fun FilterChipButton(
    title: String,
    selectedCategory: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.padding(4.dp),
        shape = RoundedCornerShape(20.dp),
        colors = if (title == selectedCategory) {
            ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0))
        } else {
            ButtonDefaults.buttonColors(containerColor = Color(0xFF64B5F6))
        }
    ) {
        Text(title)
    }
}

@Composable
fun CourseCard(
    courseName: String,
    duration: String,
    location: String,
    eligibility: String,
    onApply: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        shadowElevation = 10.dp,
        shape = RoundedCornerShape(24.dp),
        color = Color.White
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = courseName,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E3A8A)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text("⏱ Duration: $duration", fontSize = 16.sp)
            Text("📍 Location: $location", fontSize = 16.sp)
            Text("🎓 Eligibility: $eligibility", fontSize = 16.sp)

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { onApply(courseName) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4F46E5)
                )
            ) {
                Text(
                    text = "Apply Now",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ApplyScreen(
    courseName: String,
    onBack: () -> Unit,
    onSubmit: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var qualification by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBackground())
            .verticalScroll(rememberScrollState())
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Application Form", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))
        Text("Selected Course: $courseName", fontSize = 18.sp)
        Spacer(modifier = Modifier.height(25.dp))

        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Candidate Name") }, singleLine = true)
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(value = qualification, onValueChange = { qualification = it }, label = { Text("Qualification") }, singleLine = true)
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address / Village") }, minLines = 2)
        Spacer(modifier = Modifier.height(25.dp))

        Button(
            onClick = {
                val ref = FirebaseDatabase.getInstance().getReference("applications")

                val applicationData = mapOf(
                    "name" to name,
                    "phone" to phone,
                    "qualification" to qualification,
                    "address" to address,
                    "course" to courseName,
                    "status" to "pending"
                )

                ref.push().setValue(applicationData)
                onSubmit()
            },
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Submit Application")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = onBack, shape = RoundedCornerShape(14.dp)) {
            Text("Back to Courses")
        }
    }
}

@Composable
fun SuccessScreen(onHome: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBackground())
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AppLogo()
        Spacer(modifier = Modifier.height(20.dp))
        Text("Application Submitted", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(15.dp))
        Text("Application sent to training center.", fontSize = 18.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Please wait for admin approval.", fontSize = 18.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(25.dp))

        Button(onClick = onHome, shape = RoundedCornerShape(14.dp)) {
            Text("Go to Home")
        }
    }
}

@Composable
fun CentersScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(screenBackground())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Nearby Skill Centers", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(20.dp))

        CenterCard("Government Skill Center", "Bangalore", "9876543210")
        CenterCard("Rural Youth Training Center", "Tumkur", "9876501234")
        CenterCard("Namma Skill Hub", "Mysore", "9876512345")

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = onBack, shape = RoundedCornerShape(14.dp)) {
            Text("Back to Home")
        }
    }
}

@Composable
fun CenterCard(centerName: String, location: String, phone: String) {
    val context = LocalContext.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(18.dp),
        color = Color.White
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(centerName, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(5.dp))
            Text("Location: $location")
            Text("Contact: $phone")
            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://www.google.com/maps/search/$location skill center")
                    )
                    context.startActivity(intent)
                },
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Open Maps")
            }
        }
    }
}

@Composable
fun SuccessStoriesScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBackground())
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Success Stories", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(20.dp))

        StoryCard("Ravi", "Completed Electrician course and got a job in Bangalore.")
        StoryCard("Asha", "Completed Tailoring course and started self-employment.")
        StoryCard("Kiran", "Completed Coding basics and joined internship training.")

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = onBack, shape = RoundedCornerShape(14.dp)) {
            Text("Back to Home")
        }
    }
}

@Composable
fun StoryCard(name: String, story: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shadowElevation = 8.dp,
        shape = RoundedCornerShape(18.dp),
        color = Color.White
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(story)
        }
    }
}

@Composable
fun StatusScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var phone by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBackground())
            .verticalScroll(rememberScrollState())
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Check Application Status", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(25.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Enter Phone Number") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                status = ""
                course = ""
                message = "Checking..."

                FirebaseDatabase.getInstance()
                    .getReference("applications")
                    .get()
                    .addOnSuccessListener { snapshot ->
                        var found = false

                        for (data in snapshot.children) {
                            val dbPhone = data.child("phone").value.toString()

                            if (dbPhone == phone) {
                                found = true
                                status = data.child("status").value.toString()
                                course = data.child("course").value.toString()
                                message = ""
                            }
                        }

                        if (!found) {
                            message = "No application found for this phone number."
                        }
                    }
                    .addOnFailureListener {
                        message = "Unable to check status. Try again."
                    }
            },
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Check Status")
        }

        Spacer(modifier = Modifier.height(25.dp))

        if (message.isNotEmpty()) {
            Text(message, fontSize = 18.sp)
        }

        if (status.isNotEmpty()) {
            Text("Course: $course", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))
            Text("Status: $status", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(20.dp))

            if (status == "approved") {
                Button(
                    onClick = {
                        val videoUrl = when (course) {
                            "Electrician" -> "https://www.youtube.com/results?search_query=electrician+training+basics"
                            "Coding" -> "https://www.youtube.com/results?search_query=android+app+development+basics"
                            "Sewing", "Tailoring" -> "https://www.youtube.com/results?search_query=tailoring+training+basics"
                            "Plumbing" -> "https://www.youtube.com/results?search_query=plumbing+training+basics"
                            "AC Repair" -> "https://www.youtube.com/results?search_query=ac+repair+training+basics"
                            else -> "https://www.youtube.com/results?search_query=skill+development+training"
                        }

                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl))
                        context.startActivity(intent)
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Watch Course Videos")
                }
            } else {
                Text("Waiting for admin approval.", color = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        OutlinedButton(onClick = onBack) {
            Text("Back to Home")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewApp() {
    NammaSkillApp()
}