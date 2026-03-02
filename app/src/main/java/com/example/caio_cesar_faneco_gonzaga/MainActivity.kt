package com.example.caio_cesar_faneco_gonzaga

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import okhttp3.*
import org.json.JSONObject
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var editTextCep: EditText
    private lateinit var textView2: TextView
    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        editTextCep = findViewById(R.id.editTextCep)
        textView2 = findViewById(R.id.textView2)
    }

    fun executar(view: View) {
        val cep = editTextCep.text.toString().trim()
        
        if (cep.isEmpty()) {
            textView2.text = "Por favor, insira um CEP válido."
            return
        }

        val request = Request.Builder()
            .url("https://brasilapi.com.br/api/cep/v2/$cep")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("HTTP", "Erro na requisição", e)
                runOnUiThread {
                    textView2.text = "Erro: ${e.message}"
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string() ?: ""
                Log.d("HTTP", "Resposta: $body")

                runOnUiThread {
                    if (response.isSuccessful) {
                        try {
                            val json = JSONObject(body)
                            val formattedResult = buildString {
                                append("CEP: ${json.optString("cep")}\n")
                                append("Logradouro: ${json.optString("street")}\n")
                                append("Bairro: ${json.optString("neighborhood")}\n")
                                append("Cidade: ${json.optString("city")}\n")
                                append("Estado: ${json.optString("state")}")
                            }
                            textView2.text = formattedResult
                        } catch (e: Exception) {
                            textView2.text = "Erro ao processar dados: ${e.message}"
                        }
                    } else {
                        textView2.text = "Erro ${response.code}: CEP não encontrado ou falha na API"
                    }
                }
            }
        })
    }
}
