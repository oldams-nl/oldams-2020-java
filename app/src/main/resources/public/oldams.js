var OldAms = {
    init: function() {
        var initialPoint = {
            lat: 52.379189,
            lng: 4.899431
        };

        var latlng = new google.maps.LatLng(initialPoint.lat, initialPoint.lng);

        var opts = {
            zoom: 14,
            maxZoom: 18,
            minZoom: 10,
            center: latlng,
            mapTypeId: google.maps.MapTypeId.ROADMAP,
            mapTypeControl: false,
            streetViewControl: true,
            panControl: false,
            zoomControlOptions: {
                position: google.maps.ControlPosition.LEFT_TOP
            },
            styles: [
                {
                    featureType: "administrative.land_parcel",
                    stylers: [
                        { visibility: "off" }
                    ]
                },{
                    featureType: "landscape.man_made",
                    stylers: [
                        { visibility: "off" }
                    ]
                },{
                    featureType: "transit",
                    stylers: [
                        { visibility: "off" }
                    ]
                },{
                    featureType: "road.highway",
                    elementType: "labels",
                    stylers: [
                        { visibility: "off" }
                    ]
                },{
                    featureType: "poi.business",
                    stylers: [
                        { visibility: "off" }
                    ]
                }
            ]
        };

        var map = new google.maps.Map($('#map').get(0), opts);
    }
};

OldAms.init();
