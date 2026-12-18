package com.yizhizuo.weather

import kotlinx.coroutines.flow.Flow

class EventRepository(private val dao: EventDao) {

    fun observeAll(): Flow<List<EventEntity>> = dao.observeAll()

    suspend fun getAll(): List<EventEntity> = dao.getAll()

    suspend fun replaceAll(events: List<EventEntity>) {
        dao.clearAll()
        dao.insertAll(events)
    }

    suspend fun findById(id: String): EventEntity? = dao.findById(id)

    suspend fun upsert(event: EventEntity) = dao.upsert(event)

    suspend fun deleteById(id: String) = dao.deleteById(id)

    companion object {
        fun newId(): String = System.currentTimeMillis().toString()
    }
}
