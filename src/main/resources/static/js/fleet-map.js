(function () {
    "use strict";

    var mapElement = document.getElementById("fleet-map");
    var listElement = document.getElementById("fleet-vehicle-list");
    if (!mapElement || !listElement) {
        return;
    }
    if (typeof L === "undefined") {
        document.getElementById("fleet-map-fallback").textContent =
            "La carte n’a pas pu être chargée. Vérifiez votre connexion Internet.";
        return;
    }

    var map = L.map(mapElement, { scrollWheelZoom: false }).setView([0.4162, 9.4673], 13);
    document.getElementById("fleet-map-fallback").hidden = true;
    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 19,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
    }).addTo(map);

    var route = [
        [0.4085, 9.4535], [0.4115, 9.4605], [0.4162, 9.4680],
        [0.4225, 9.4715], [0.4270, 9.4650], [0.4240, 9.4560],
        [0.4175, 9.4510], [0.4110, 9.4500]
    ];
    var parkedSpots = [
        [0.4055, 9.4625], [0.4290, 9.4540], [0.4145, 9.4790],
        [0.4320, 9.4700], [0.4020, 9.4500], [0.4200, 9.4440]
    ];
    var workshopSpot = [0.4188, 9.4600];
    var vehicles = [];
    var vehicleItems = Array.prototype.slice.call(
        listElement.querySelectorAll(".fleet-vehicle-item[data-id]")
    );

    function category(status) {
        if (status === "AFFECTE") {
            return "moving";
        }
        return status === "EN_MAINTENANCE" ? "maintenance" : "parked";
    }

    function statusLabel(status) {
        if (status === "AFFECTE") {
            return "En circulation (simulation)";
        }
        if (status === "EN_MAINTENANCE") {
            return "En maintenance";
        }
        return status === "HORS_SERVICE" ? "Hors service" : "Disponible";
    }

    function markerIcon(kind) {
        var variant = kind === "maintenance" ? " fleet-marker-maintenance"
            : kind === "parked" ? " fleet-marker-parked" : "";
        return L.divIcon({
            className: "",
            html: '<span class="fleet-marker' + variant + '" aria-hidden="true">' +
                '<svg viewBox="0 0 24 24"><path d="M18.92 6.01A1.5 1.5 0 0 0 17.5 5h-11a1.5 1.5 0 0 0-1.42 1.01L3 12v8a1 1 0 0 0 1 1h1a1 1 0 0 0 1-1v-1h12v1a1 1 0 0 0 1 1h1a1 1 0 0 0 1-1v-8l-2.08-5.99ZM6.5 7h11l1.4 4H5.1l1.4-4ZM6 16a1.5 1.5 0 1 1 0-3 1.5 1.5 0 0 1 0 3Zm12 0a1.5 1.5 0 1 1 0-3 1.5 1.5 0 0 1 0 3Z"/></svg></span>',
            iconSize: [32, 38],
            iconAnchor: [16, 36],
            popupAnchor: [0, -34]
        });
    }

    function popupContent(vehicle) {
        var content = document.createElement("div");
        content.className = "fleet-popup";
        var registration = document.createElement("strong");
        registration.textContent = vehicle.registration;
        var model = document.createElement("span");
        model.textContent = vehicle.brand + " " + vehicle.model;
        var state = document.createElement("span");
        state.textContent = statusLabel(vehicle.status);
        content.appendChild(registration);
        content.appendChild(model);
        content.appendChild(state);
        return content;
    }

    vehicleItems.forEach(function (item, index) {
        var status = item.getAttribute("data-status");
        var kind = category(status);
        var vehicle = {
            item: item,
            registration: item.getAttribute("data-registration"),
            brand: item.getAttribute("data-brand"),
            model: item.getAttribute("data-model"),
            status: status,
            kind: kind,
            routeIndex: index % route.length,
            marker: null
        };
        var position = kind === "moving" ? route[vehicle.routeIndex]
            : kind === "maintenance" ? workshopSpot
                : parkedSpots[index % parkedSpots.length];

        vehicle.marker = L.marker(position, {
            icon: markerIcon(kind),
            title: vehicle.registration,
            keyboard: true
        }).addTo(map);
        vehicle.marker.bindPopup(popupContent(vehicle));
        vehicle.marker.on("click", function () {
            vehicle.item.scrollIntoView({ block: "nearest", behavior: "smooth" });
        });
        vehicle.item.querySelector(".fleet-vehicle-button").addEventListener("click", function () {
            map.setView(vehicle.marker.getLatLng(), Math.max(map.getZoom(), 15));
            vehicle.marker.openPopup();
        });
        vehicles.push(vehicle);
    });

    document.getElementById("moving-count").textContent = vehicles.filter(function (vehicle) {
        return vehicle.kind === "moving";
    }).length;
    document.getElementById("maintenance-count").textContent = vehicles.filter(function (vehicle) {
        return vehicle.kind === "maintenance";
    }).length;

    document.querySelectorAll(".fleet-filter").forEach(function (button) {
        button.addEventListener("click", function () {
            var filter = button.getAttribute("data-filter");
            document.querySelectorAll(".fleet-filter").forEach(function (filterButton) {
                var active = filterButton === button;
                filterButton.classList.toggle("is-active", active);
                filterButton.setAttribute("aria-pressed", String(active));
            });
            vehicles.forEach(function (vehicle) {
                var visible = filter === "all" || vehicle.kind === filter;
                vehicle.item.hidden = !visible;
                if (visible && !map.hasLayer(vehicle.marker)) {
                    vehicle.marker.addTo(map);
                } else if (!visible && map.hasLayer(vehicle.marker)) {
                    map.removeLayer(vehicle.marker);
                }
            });
        });
    });

    window.setInterval(function () {
        vehicles.forEach(function (vehicle) {
            if (vehicle.kind !== "moving") {
                return;
            }
            vehicle.routeIndex = (vehicle.routeIndex + 1) % route.length;
            vehicle.marker.setLatLng(route[vehicle.routeIndex]);
        });
    }, 2600);

    window.setTimeout(function () {
        map.invalidateSize();
    }, 0);
}());
