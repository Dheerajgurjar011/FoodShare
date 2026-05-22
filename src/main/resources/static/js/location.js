document.addEventListener('DOMContentLoaded', function() {
    const mapElement = document.getElementById('map');
    if (!mapElement) return;

    // Initialize map
    const map = L.map('map').setView([20.5937, 78.9629], 5); // Default to India center

    // Add OpenStreetMap tiles
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
    }).addTo(map);

    const volunteerId = document.getElementById('volunteerId').value;
    const userRole = document.getElementById('userRole').value;
    const csrfToken = document.getElementById('csrfToken').value;
    
    let marker = null;
    let watchId = null;
    let fetchInterval = null;

    // Custom Icon
    const deliveryIcon = L.icon({
        iconUrl: 'https://cdn-icons-png.flaticon.com/512/3063/3063822.png', // A generic delivery truck icon
        iconSize: [40, 40],
        iconAnchor: [20, 40],
        popupAnchor: [0, -40]
    });

    if (userRole === 'Volunteer') {
        // Broadcast location
        startBroadcasting();

        document.getElementById('stopTrackingBtn').addEventListener('click', function() {
            stopBroadcasting();
        });
    } else {
        // Fetch location for NGO/Admin
        startFetching();
    }

    function updateMapMarker(lat, lng, popupText = "Volunteer Location") {
        const latLng = [lat, lng];
        if (!marker) {
            marker = L.marker(latLng, {icon: deliveryIcon}).addTo(map);
            marker.bindPopup(`<b>${popupText}</b>`).openPopup();
            map.setView(latLng, 15);
        } else {
            marker.setLatLng(latLng);
            map.setView(latLng); // optionally pan to new location
        }
    }

    // --- Broadcaster Logic (Volunteer) ---
    function startBroadcasting() {
        if ("geolocation" in navigator) {
            watchId = navigator.geolocation.watchPosition(
                function(position) {
                    const lat = position.coords.latitude;
                    const lng = position.coords.longitude;
                    
                    updateMapMarker(lat, lng, "You are here");
                    sendLocationToServer(lat, lng);
                    
                    document.getElementById('statusText').innerText = "Broadcasting Location";
                    document.getElementById('lastUpdatedText').innerText = "Updated just now";
                    document.getElementById('statusDot').classList.remove('inactive');
                },
                function(error) {
                    console.error("Error getting location: ", error);
                    document.getElementById('statusText').innerText = "Location Error";
                    document.getElementById('lastUpdatedText').innerText = "Please enable GPS";
                    document.getElementById('statusDot').classList.add('inactive');
                },
                { enableHighAccuracy: true, maximumAge: 10000, timeout: 5000 }
            );
        } else {
            alert("Geolocation is not supported by your browser");
        }
    }

    function sendLocationToServer(lat, lng) {
        const formData = new URLSearchParams();
        formData.append('latitude', lat);
        formData.append('longitude', lng);
        if(csrfToken) formData.append('_csrf', csrfToken);

        fetch('/location/update', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: formData.toString()
        }).catch(err => console.error("Error updating location", err));
    }

    function stopBroadcasting() {
        if (watchId) {
            navigator.geolocation.clearWatch(watchId);
        }
        
        const formData = new URLSearchParams();
        if(csrfToken) formData.append('_csrf', csrfToken);
        
        fetch('/location/deactivate', {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: formData.toString()
        }).then(() => {
            document.getElementById('statusText').innerText = "Tracking Stopped";
            document.getElementById('lastUpdatedText').innerText = "Location is no longer shared";
            document.getElementById('statusDot').classList.add('inactive');
            document.getElementById('stopTrackingBtn').style.display = 'none';
        });
    }

    // --- Fetcher Logic (NGO/Admin) ---
    function startFetching() {
        if (!volunteerId) return;

        // Fetch immediately, then every 5 seconds
        fetchLocationFromServer();
        fetchInterval = setInterval(fetchLocationFromServer, 5000);
    }

    function fetchLocationFromServer() {
        fetch(`/location/get/${volunteerId}`)
            .then(response => {
                if (!response.ok) throw new Error("Location inactive or not found");
                return response.json();
            })
            .then(data => {
                updateMapMarker(data.latitude, data.longitude, "Volunteer is here");
                
                const lastUpdated = new Date(data.lastUpdated);
                document.getElementById('statusText').innerText = "Volunteer is Active";
                document.getElementById('lastUpdatedText').innerText = `Last seen: ${lastUpdated.toLocaleTimeString()}`;
                document.getElementById('statusDot').classList.remove('inactive');
            })
            .catch(error => {
                console.log(error);
                document.getElementById('statusText').innerText = "Tracking Inactive";
                document.getElementById('lastUpdatedText').innerText = "Volunteer is currently offline";
                document.getElementById('statusDot').classList.add('inactive');
            });
    }
});
