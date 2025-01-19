package io.openbeta.location.di

import dev.jordond.compass.geolocation.Geolocator
import dev.jordond.compass.geolocation.MobileGeolocator
import io.openbeta.location.CompassLocationService
import io.openbeta.location.LocationService
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val locationModule = module {

  single<Geolocator> { MobileGeolocator() }

  singleOf(::CompassLocationService) bind LocationService::class
}
