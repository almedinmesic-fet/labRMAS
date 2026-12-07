package ba.untz.attendance1

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET

/*
Zadatak 12 – Tabela sabotaža (prije popravki u Zadatku 13):
1. extra_field.json  | Predviđam: Greška | Desilo se: Greška na ekranu (SerializationException - unknown key 'hobby')
2. no_photo.json     | Predviđam: Greška | Desilo se: Greška na ekranu (SerializationException - missing field 'photoUrl')
3. null_name.json    | Predviđam: Greška | Desilo se: Greška na ekranu (SerializationException - expected string, got null)
4. wrong_type.json   | Predviđam: Greška | Desilo se: Greška na ekranu (SerializationException - failed to parse int)
5. broken.json       | Predviđam: Greška | Desilo se: Greška na ekranu (SerializationException - syntax error / missing comma)
6. bad_image.json    | Predviđam: Lista  | Desilo se: Lista se prikazuje, loša slika dobija crveni error krug (Coil)
7. missing.json      | Predviđam: Greška | Desilo se: Greška na ekranu (HttpException - HTTP 404 Not Found)

Zadatak 13 – Za koje sabotaže je ispravno da aplikacija prikaže grešku?
Ispravno je prikazati grešku za:
- null_name.json i wrong_type.json: Student bez imena ili sa pogrešnim tipom ID-a je nevalidan domenski podatak i ne smije se prikazati polovično.
- broken.json: Sintaksno neispravan JSON znači da je odgovor servera oštećen i ne može se pouzdano pročitati.
- missing.json (HTTP 404): Resurs na serveru ne postoji, pa korisnik mora biti obaviješten da podaci nisu dostupni.
*/

const val STUDENTS_PATH = "api/students.json"

interface StudentsApi {
    @GET(STUDENTS_PATH)
    suspend fun getStudents(): List<StudentDto>
}

object Network {
    private const val BASE_URL = "https://raw.githubusercontent.com/lejlasaricgt/rmas-api/main/"
    val json = Json {
        ignoreUnknownKeys = true
    }

    val api: StudentsApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(StudentsApi::class.java)
}