package mx.edu.utez.hotel.data.local.dao

import androidx.room.*
import mx.edu.utez.hotel.data.local.entity.UsuarioEntity

@Dao
interface UsuarioDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsuario(usuario: UsuarioEntity): Long

    @Query("SELECT * FROM usuarios WHERE correoElectronico = :correo AND contrasena = :pass LIMIT 1")
    suspend fun login(correo: String, pass: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE idUsuario = :id")
    suspend fun getUsuarioById(id: Int): UsuarioEntity?

    @Update
    suspend fun updateUsuario(usuario: UsuarioEntity)
}