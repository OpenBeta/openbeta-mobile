package io.openbeta.location.di

import dev.jordond.compass.geolocation.Geolocator
import dev.jordond.compass.geolocation.MobileGeolocator
import io.openbeta.location.CompassLocationService
import io.openbeta.location.LocationService
import io.openbeta.util.coroutines.di.DefaultContext
import org.koin.dsl.module
import kotlin.coroutines.CoroutineContext

val locationModule = module {

  single<Geolocator> { MobileGeolocator() }

  single<LocationService> {
    CompassLocationService(
      geolocator = get<Geolocator>(),
      coroutineContext = get<CoroutineContext>(DefaultContext),
    )
  }
}
