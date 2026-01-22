package com.example.foodcrudapp

import android.os.Bundle
import android.util.Patterns
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var etId: EditText
    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var recyclerView: RecyclerView

    private lateinit var databaseRef: DatabaseReference
    private lateinit var adapter: UserAdapter
    private val userList = ArrayList<User>()


    // 🔹 Simple math captcha generator
    private fun generateCaptcha(): Pair<String, Int> {
        val a = (1..10).random()
        val b = (1..10).random()
        val question = "$a + $b = ?"
        val answer = a + b
        return Pair(question, answer)
    }



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 🔹 Bind Views
        etId = findViewById(R.id.etId)
        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        recyclerView = findViewById(R.id.recyclerView)

        // 🔹 RecyclerView setup
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = UserAdapter(userList)
        recyclerView.adapter = adapter

        // 🔹 Firebase reference
        databaseRef = FirebaseDatabase.getInstance().getReference("users")

        // 🔹 Button clicks
        findViewById<Button>(R.id.btnAdd).setOnClickListener {
            checkCaptchaAndPerform { addUser() }
        }

        findViewById<Button>(R.id.btnUpdate).setOnClickListener {
            checkCaptchaAndPerform { updateUser() }
        }
        findViewById<Button>(R.id.btnDelete).setOnClickListener {
            checkCaptchaAndPerform { deleteUser() }
        }
        findViewById<Button>(R.id.btnRead).setOnClickListener {
            readUsersWithCaptcha()
        }

        // 🔹 Read data
//        readUsers()
    }

    // ✅ Email validation
    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    // ✅ CREATE
    private fun addUser() {
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()

        if (name.isEmpty() || email.isEmpty()) {
            toast("All fields required")
            return
        }

        if (!isValidEmail(email)) {
            toast("Invalid email")
            return
        }

        val id = databaseRef.push().key ?: return
        val user = User(id, name, email)

        databaseRef.child(id).setValue(user)
            .addOnSuccessListener {
                toast("User Added")
                clearFields()
            }
            .addOnFailureListener {
                toast("Failed to add user")
            }
    }

    // ✅ READ
    private fun readUsersOnce() {
        databaseRef.get().addOnSuccessListener { snapshot ->
            userList.clear()
            for (data in snapshot.children) {
                val user = data.getValue(User::class.java)
                if (user != null) userList.add(user)
            }
            adapter.notifyDataSetChanged()
        }.addOnFailureListener {
            toast("Failed to load data")
        }
    }

    // ✅ UPDATE
    private fun updateUser() {
        val id = etId.text.toString().trim()
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()

        if (id.isEmpty()) {
            toast("Enter ID")
            return
        }

        if (!isValidEmail(email)) {
            toast("Invalid email")
            return
        }

        val user = User(id, name, email)
        databaseRef.child(id).setValue(user)
            .addOnSuccessListener {
                toast("User Updated")
                clearFields()
            }
            .addOnFailureListener {
                toast("Update failed")
            }
    }

    // ✅ DELETE
    private fun deleteUser() {
        val id = etId.text.toString().trim()

        if (id.isEmpty()) {
            toast("Enter ID")
            return
        }

        databaseRef.child(id).removeValue()
            .addOnSuccessListener {
                toast("User Deleted")
                clearFields()
            }
            .addOnFailureListener {
                toast("Delete failed")
            }
    }



    private fun checkCaptchaAndPerform(action: () -> Unit) {
        val (question, answer) = generateCaptcha()
        val etCaptcha = EditText(this)
        etCaptcha.inputType = android.text.InputType.TYPE_CLASS_NUMBER

        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Solve this captcha")
            .setMessage(question)
            .setView(etCaptcha)
            .setPositiveButton("Submit") { _, _ ->
                val userAnswer = etCaptcha.text.toString()
                if (userAnswer.isNotEmpty() && userAnswer.toInt() == answer) {
                    action()  // ✅ perform the action (Add/Update/Delete)
                } else {
                    Toast.makeText(this, "Wrong answer! Try again.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .create()
        dialog.show()
    }
    private fun readUsersWithCaptcha() {
        checkCaptchaAndPerform {
            readUsersOnce()  // This is your existing readUsers function
            toast("Data loaded")
        }
    }

    // 🔹 Helper functions
    private fun clearFields() {
        etId.text.clear()
        etName.text.clear()
        etEmail.text.clear()
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}
