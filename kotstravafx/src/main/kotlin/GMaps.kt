
import io.github.makbn.jlmap.JLMapView
import io.github.makbn.jlmap.JLProperties
import io.github.makbn.jlmap.listener.OnJLMapViewListener
import io.github.makbn.jlmap.model.JLLatLng
import io.github.makbn.jlmap.model.JLOptions
import io.jenetics.jpx.GPX
import io.jenetics.jpx.Track
import javafx.application.Application
import javafx.scene.Scene
import javafx.scene.paint.Color
import javafx.stage.Stage
import java.io.File


/**
 * @author Tim Dalton (OCI) .
 */
class GMaps : Application() {

    @Throws(Exception::class)
    override fun start(stage: Stage) {
        val map = JLMapView.builder()
            .mapType(JLProperties.MapType.OSM_MAPNIK)
            .startCoordinate(
                JLLatLng.builder()
                    .lat(38.533899)
                    .lng(-90.50261)
                    .build()
            )
            .showZoomController(true)
            .build()

        stage.title = "JavaFX and Leaflet"
        stage.scene = Scene(map)

        map.setMapListener(object : OnJLMapViewListener {
            override fun mapLoadedSuccessfully(mapView: JLMapView) {
                drawMarkers(mapView)
            }

            override fun mapFailed() {
                TODO("Not yet implemented")
            }
        })

        stage.show();
    }

    fun drawMarkers(map: JLMapView) {
        map.uiLayer.addMarker(
            JLLatLng.builder()
                .lat(38.533899)
                .lng(-90.50261)
                .build(), "Home", false
        )

        map.setView(JLLatLng.builder()
            .lat(38.533899)
            .lng(-90.50261)
            .build());

        map.getControlLayer().setZoom(12);

        val gpxDir = File("./gpx")
        if (gpxDir.exists() && gpxDir.isDirectory) {
            gpxDir.listFiles({ file, s -> s.endsWith(".gpx") })
                .forEach { file ->
                    GPX.read(file.path).tracks()
                        .flatMap(Track::segments)
                        .forEach({ segment ->
                            map.getVectorLayer().addPolyline(segment.points()
                                .map { point ->
                                    JLLatLng.builder()
                                        .lat(point.latitude.toDegrees())
                                        .lng( point.longitude.toDegrees())
                                        .build()
                                }.toList().toTypedArray(),
                                JLOptions.builder()
                                    .color(if (file.name.endsWith("Run.gpx"))
                                            { Color.RED }
                                        else if (file.name.endsWith("Ride.gpx"))
                                            { Color.BLUE }
                                        else
                                            { Color.GREEN })
                                    .build())
                        })
                }
        }
    }
}

fun main(args: Array<String>) {
    Application.launch(GMaps::class.java, *args)
}




