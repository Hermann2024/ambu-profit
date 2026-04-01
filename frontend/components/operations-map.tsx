"use client";

import Map, { Layer, Marker, Source, type ViewState } from "react-map-gl";
import "mapbox-gl/dist/mapbox-gl.css";

type AmbulanceMarker = {
  id: string;
  label: string;
  latitude: number;
  longitude: number;
  status: string;
  zone: string;
};

type DispatchCandidate = {
  label: string;
  routePath?: number[][];
};

type OperationsMapProps = {
  ambulances: AmbulanceMarker[];
  dispatchCandidate: DispatchCandidate | null;
};

const defaultView: ViewState = {
  latitude: 50.62925,
  longitude: 3.057256,
  zoom: 9.6,
  bearing: 0,
  pitch: 0,
  padding: { top: 0, bottom: 0, left: 0, right: 0 }
};

export function OperationsMap({ ambulances, dispatchCandidate }: OperationsMapProps) {
  const token = process.env.NEXT_PUBLIC_MAPBOX_TOKEN;
  const path = dispatchCandidate?.routePath ?? [];

  if (!token) {
    return (
      <div className="map-fallback">
        <div className="map-fallback-head">
          <strong>Carte operationnelle Nord-Pas-de-Calais</strong>
          <p>Definir `NEXT_PUBLIC_MAPBOX_TOKEN` pour activer la carte interactive Mapbox.</p>
        </div>
        <div className="map-mock" aria-label="Mock de la carte sur le Nord-Pas-de-Calais">
          <div className="map-mock-water" />
          <div className="map-mock-ring ring-a" />
          <div className="map-mock-ring ring-b" />
          <div className="map-mock-route route-main" />
          <div className="map-mock-route route-east" />
          <span className="map-label lille">Lille</span>
          <span className="map-label roubaix">Roubaix</span>
          <span className="map-label tourcoing">Tourcoing</span>
          <span className="map-label lens">Lens</span>
          <span className="map-label dunkerque">Dunkerque</span>
          <span className="map-pin pin-primary">Base Lille</span>
          <span className="map-pin pin-secondary">CH Roubaix</span>
          <span className="map-pin pin-accent">Pole Lens</span>
        </div>
        <p>{dispatchCandidate ? `Trajet recommande: ${dispatchCandidate.label}` : "Aucune recommandation disponible."}</p>
      </div>
    );
  }

  return (
    <div className="map-live">
      <Map
        initialViewState={defaultView}
        mapboxAccessToken={token}
        mapStyle="mapbox://styles/mapbox/dark-v11"
      >
        {ambulances.map((ambulance) => (
          <Marker
            key={ambulance.id}
            latitude={ambulance.latitude}
            longitude={ambulance.longitude}
            anchor="bottom"
          >
            <div className={ambulance.status === "IDLE" ? "marker idle" : "marker busy"}>
              <span>{ambulance.label}</span>
            </div>
          </Marker>
        ))}
        {path.length >= 2 ? (
          <Source
            id="dispatch-route"
            type="geojson"
            data={{
              type: "Feature",
              geometry: {
                type: "LineString",
                coordinates: path
              },
              properties: {}
            }}
          >
            <Layer
              id="dispatch-route-line"
              type="line"
              paint={{
                "line-color": "#22c55e",
                "line-width": 4,
                "line-opacity": 0.85
              }}
            />
          </Source>
        ) : null}
      </Map>
    </div>
  );
}
