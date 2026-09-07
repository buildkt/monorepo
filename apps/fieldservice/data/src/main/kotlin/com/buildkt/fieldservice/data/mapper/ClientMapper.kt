package com.buildkt.fieldservice.data.mapper

import com.buildkt.fieldservice.data.local.ClientEntity
import com.buildkt.fieldservice.data.local.LocationEntity
import com.buildkt.fieldservice.data.remote.ClientDto
import com.buildkt.fieldservice.data.remote.LocationDto
import com.buildkt.fieldservice.domain.Client
import com.buildkt.fieldservice.domain.Location

fun ClientDto.toEntity(): ClientEntity = ClientEntity(
    id = id,
    name = name,
    contactEmail = contactEmail,
    phone = phone
)

fun ClientEntity.toDomain(): Client = Client(
    id = id,
    name = name,
    contactEmail = contactEmail,
    phone = phone
)

fun LocationDto.toEntity(): LocationEntity = LocationEntity(
    id = id,
    clientId = clientId,
    address = address,
    latitude = latitude,
    longitude = longitude
)

fun LocationEntity.toDomain(): Location = Location(
    id = id,
    clientId = clientId,
    address = address,
    latitude = latitude,
    longitude = longitude
)
