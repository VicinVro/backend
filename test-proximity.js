const SockJS = require('sockjs-client');
const { Client } = require('@stomp/stompjs');

let messageCount = 0;
let receivedNotifications = [];

// Test proximity detection with multiple users
function testProximityDetection() {
    console.log('=== Testing Proximity Detection Feature ===\n');
    
    const stompClient = new Client({
        webSocketFactory: () => new SockJS('http://localhost:8345/ws'),
        debug: (str) => {
            if (str.includes('Received data') || str.includes('payload')) {
                // Log important messages only
            }
        }
    });
    
    stompClient.onConnect = function(frame) {
        console.log('✅ Connected to WebSocket\n');
        
        // Subscribe to receive nearby users updates
        stompClient.subscribe('/user/queue/fetch/nearbyUsers', function(message) {
            messageCount++;
            const data = JSON.parse(message.body);
            receivedNotifications.push(data);
            console.log(`📧 Notification ${messageCount} - Nearby users:`, 
                data.data?.nearbyUsers?.length || 0, 'users found');
            if (data.data?.nearbyUsers && data.data.nearbyUsers.length > 0) {
                data.data.nearbyUsers.forEach((user, index) => {
                    console.log(`   User ${index + 1}: ${user.userId} at (${user.latitude}, ${user.longitude})`);
                });
            }
            console.log('');
        });
        
        runProximityTests(stompClient);
    };
    
    stompClient.onStompError = function(error) {
        console.error('❌ WebSocket connection error:', error);
    };
    
    stompClient.activate();
}

function runProximityTests(stompClient) {
    console.log('🚀 Starting proximity tests...\n');
    
    // Test 1: Place first user in Times Square, NYC
    console.log('Test 1: Placing User A in Times Square, NYC');
    const userA = {
        userId: '550e8400-e29b-41d4-a716-446655440001',
        latitude: 40.7580,  // Times Square
        longitude: -73.9855,
        radius: 5.0,
        lastUpdated: new Date().toISOString()
    };
    stompClient.publish({destination: "/api/v1/user/location/update", body: JSON.stringify(userA)});
    
    // Test 2: Place second user in Central Park (close by - should trigger notification)
    setTimeout(() => {
        console.log('Test 2: Placing User B in Central Park (~2km from User A)');
        const userB = {
            userId: '550e8400-e29b-41d4-a716-446655440002',
            latitude: 40.7829,  // Central Park
            longitude: -73.9654,
            radius: 5.0,
            lastUpdated: new Date().toISOString()
        };
        stompClient.publish({destination: "/api/v1/user/location/update", body: JSON.stringify(userB)});
    }, 2000);
    
    // Test 3: Place third user in Brooklyn (far away - should not see others)
    setTimeout(() => {
        console.log('Test 3: Placing User C in Brooklyn (~8km from others)');
        const userC = {
            userId: '550e8400-e29b-41d4-a716-446655440003',
            latitude: 40.6892,  // Brooklyn
            longitude: -73.9442,
            radius: 5.0,
            lastUpdated: new Date().toISOString()
        };
        stompClient.publish({destination: "/api/v1/user/location/update", body: JSON.stringify(userC)});
    }, 4000);
    
    // Test 4: Move User C closer to see if proximity notifications trigger
    setTimeout(() => {
        console.log('Test 4: Moving User C closer to Times Square (~3km)');
        const userCMoved = {
            userId: '550e8400-e29b-41d4-a716-446655440003',
            latitude: 40.7505,  // Closer to Times Square
            longitude: -73.9934,
            radius: 5.0,
            lastUpdated: new Date().toISOString()
        };
        stompClient.publish({destination: "/api/v1/user/location/update", body: JSON.stringify(userCMoved)});
    }, 6000);
    
    // Analyze results
    setTimeout(() => {
        console.log('📊 Test Results Summary:');
        console.log(`Total notifications received: ${messageCount}`);
        console.log('Expected behavior:');
        console.log('- User A should see User B when B joins (they are ~2km apart)');
        console.log('- User B should see User A when B joins');
        console.log('- User C initially should not see others (8km away)');
        console.log('- When User C moves closer, all three should see each other');
        console.log('\nActual notifications:', receivedNotifications.length);
        
        stompClient.deactivate();
        console.log('\n✅ Proximity detection test completed!');
    }, 10000);
}

testProximityDetection();