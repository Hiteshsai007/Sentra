import { useEffect, useRef } from 'react'
import L from 'leaflet'
import type { LocationData } from '../services/api'

interface LiveMapProps {
  location: LocationData | null
  locationHistory: LocationData[]
}

export default function LiveMap({ location, locationHistory }: LiveMapProps) {
  const mapRef = useRef<HTMLDivElement>(null)
  const mapInstance = useRef<L.Map | null>(null)
  const markerRef = useRef<L.Marker | null>(null)
  const accuracyCircleRef = useRef<L.Circle | null>(null)
  const pathRef = useRef<L.Polyline | null>(null)

  // Initialize map
  useEffect(() => {
    if (!mapRef.current || mapInstance.current) return

    const map = L.map(mapRef.current, {
      center: [12.9716, 77.5946],
      zoom: 15,
      zoomControl: true,
      attributionControl: true,
    })

    // Dark map tiles
    L.tileLayer('https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png', {
      attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OSM</a> &copy; <a href="https://carto.com/">CARTO</a>',
      subdomains: 'abcd',
      maxZoom: 19,
    }).addTo(map)

    mapInstance.current = map

    return () => {
      map.remove()
      mapInstance.current = null
    }
  }, [])

  // Update marker on location change
  useEffect(() => {
    if (!mapInstance.current || !location) return

    const { lat, lng, accuracy_m } = location
    const latlng: L.LatLngExpression = [lat, lng]

    // Custom pulsing marker
    const pulseIcon = L.divIcon({
      className: '',
      html: `
        <div style="position:relative;width:24px;height:24px;">
          <div style="position:absolute;top:0;left:0;width:24px;height:24px;border-radius:50%;background:rgba(255,77,77,0.3);animation:pulse 2s infinite;"></div>
          <div style="position:absolute;top:4px;left:4px;width:16px;height:16px;border-radius:50%;background:#ff4d4d;border:3px solid #fff;box-shadow:0 0 20px rgba(255,77,77,0.6);"></div>
        </div>
      `,
      iconSize: [24, 24],
      iconAnchor: [12, 12],
    })

    if (markerRef.current) {
      markerRef.current.setLatLng(latlng)
    } else {
      markerRef.current = L.marker(latlng, { icon: pulseIcon }).addTo(mapInstance.current)
    }

    // Accuracy circle
    if (accuracy_m) {
      if (accuracyCircleRef.current) {
        accuracyCircleRef.current.setLatLng(latlng)
        accuracyCircleRef.current.setRadius(accuracy_m)
      } else {
        accuracyCircleRef.current = L.circle(latlng, {
          radius: accuracy_m,
          color: 'rgba(255, 77, 77, 0.3)',
          fillColor: 'rgba(255, 77, 77, 0.08)',
          fillOpacity: 0.8,
          weight: 1,
        }).addTo(mapInstance.current)
      }
    }

    // Smooth pan to new location
    mapInstance.current.panTo(latlng, { animate: true, duration: 1 })
  }, [location])

  // Draw path from location history
  useEffect(() => {
    if (!mapInstance.current || locationHistory.length < 2) return

    const points: L.LatLngExpression[] = locationHistory.map(l => [l.lat, l.lng])

    if (pathRef.current) {
      pathRef.current.setLatLngs(points)
    } else {
      pathRef.current = L.polyline(points, {
        color: '#ff4d4d',
        weight: 3,
        opacity: 0.6,
        dashArray: '8, 12',
        lineCap: 'round',
      }).addTo(mapInstance.current)
    }
  }, [locationHistory])

  return (
    <div
      ref={mapRef}
      id="live-map"
      style={{
        width: '100%',
        height: '100%',
        borderRadius: 0,
      }}
    />
  )
}
