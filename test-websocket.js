const SockJS = require('sockjs-client');
const { Client } = require('@stomp/stompjs');

// Test the WebSocket connection
function testWebSocket() {
    console.log('Testing WebSocket connection to localhost:8345/ws...');
    
    const stompClient = new Client({
        webSocketFactory: () => new SockJS('http://localhost:8345/ws'),
        debug: (str) => console.log('STOMP:', str)
    });
    
    stompClient.onConnect = function(frame) {
        console.log('✅ Connected to WebSocket:', frame);
        
        // Subscribe to receive nearby users updates
        stompClient.subscribe('/user/queue/fetch/nearbyUsers', function(message) {
            console.log('📧 Received nearby users notification:', JSON.parse(message.body));
        });
        
        // Test sending a location update
        const testLocationData = {
            userId: '550e8400-e29b-41d4-a716-446655440001',
            latitude: 40.7128,
            longitude: -74.0060,
            radius: 5.0,
            lastUpdated: new Date().toISOString()
        };
        
        console.log('📍 Sending location update:', testLocationData);
        stompClient.publish({destination: "/api/v1/user/location/update", body: JSON.stringify(testLocationData)});
        
        // Test second user nearby
        setTimeout(() => {
            const testLocationData2 = {
                userId: '550e8400-e29b-41d4-a716-446655440002',
                latitude: 40.7589,  // Central Park (close to first user)
                longitude: -73.9851,
                radius: 5.0,
                lastUpdated: new Date().toISOString()
            };
            
            console.log('📍 Sending second user location update:', testLocationData2);
            stompClient.publish({destination: "/api/v1/user/location/update", body: JSON.stringify(testLocationData2)});
        }, 2000);
        
        // Close connection after 10 seconds
        setTimeout(() => {
            console.log('🔌 Closing WebSocket connection');
            stompClient.deactivate();
        }, 10000);
    };
    
    stompClient.onStompError = function(error) {
        console.error('❌ WebSocket connection error:', error);
    };
    
    stompClient.activate();
}

testWebSocket();