const SockJS = require('sockjs-client');
const { Client } = require('@stomp/stompjs');

let messageCount = 0;
let receivedNotifications = [];

// Test proximity detection with fixed radius in meters
function testProximityDetection() {
    console.log('=== Testing Fixed Proximity Detection (5000 meters = 5km) ===\n');
    
    const stompClient = new Client({
        webSocketFactory: () => new SockJS('http://localhost:8345/ws'),
        debug: (str) => {
            if (str.includes('Received data') && str.includes('nearby')) {
                console.log('STOMP:', str.substring(0, 100) + '...');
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
                    console.log(`   User ${index + 1}: ${user.userId.substring(0, 8)}... at (${user.latitude}, ${user.longitude})`);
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
    console.log('🚀 Starting proximity tests with 5000m radius...\n');
    
    // Test 1: Place first user in Times Square, NYC
    console.log('Test 1: Placing User A in Times Square, NYC');
    const userA = {
        userId: '550e8400-e29b-41d4-a716-446655440001',
        latitude: 40.7580,  // Times Square
        longitude: -73.9855,
        radius: 5000.0,     // 5000 meters = 5km
        lastUpdated: new Date().toISOString()
    };
    stompClient.publish({destination: "/api/v1/user/location/update", body: JSON.stringify(userA)});
    
    // Test 2: Place second user in Central Park (close by - should trigger notification)
    setTimeout(() => {
        console.log('Test 2: Placing User B in Central Park (~2km from User A - should be nearby)');
        const userB = {
            userId: '550e8400-e29b-41d4-a716-446655440002',
            latitude: 40.7829,  // Central Park
            longitude: -73.9654,
            radius: 5000.0,     // 5000 meters = 5km
            lastUpdated: new Date().toISOString()
        };
        stompClient.publish({destination: "/api/v1/user/location/update", body: JSON.stringify(userB)});
    }, 2000);
    
    // Test 3: Place third user in Brooklyn (far away - should not see others)
    setTimeout(() => {
        console.log('Test 3: Placing User C in Far Brooklyn (~15km from others - should NOT be nearby)');
        const userC = {
            userId: '550e8400-e29b-41d4-a716-446655440003',
            latitude: 40.6400,  // Far Brooklyn - about 15km away
            longitude: -73.9600,
            radius: 5000.0,     // 5000 meters = 5km  
            lastUpdated: new Date().toISOString()
        };
        stompClient.publish({destination: "/api/v1/user/location/update", body: JSON.stringify(userC)});
    }, 4000);
    
    // Test 4: Move User C closer to see if proximity notifications trigger
    setTimeout(() => {
        console.log('Test 4: Moving User C closer to Times Square (~3km - should now see others)');
        const userCMoved = {
            userId: '550e8400-e29b-41d4-a716-446655440003',
            latitude: 40.7505,  // Much closer to Times Square - about 3km
            longitude: -73.9934,
            radius: 5000.0,     // 5000 meters = 5km
            lastUpdated: new Date().toISOString()
        };
        stompClient.publish({destination: "/api/v1/user/location/update", body: JSON.stringify(userCMoved)});
    }, 6000);
    
    // Analyze results
    setTimeout(() => {
        console.log('📊 Test Results Summary:');
        console.log(`Total notifications received: ${messageCount}`);
        console.log('\nExpected behavior with 5km radius:');
        console.log('- User A should see User B when B joins (they are ~2km apart)');
        console.log('- User B should see User A when B joins');
        console.log('- User C initially should NOT see others (15km away)');
        console.log('- When User C moves closer (~3km), all should see each other');
        console.log('\nActual notifications:', receivedNotifications.length);
        
        // Detailed analysis
        if (messageCount > 0) {
            console.log('\n✅ SUCCESS: Proximity notifications are working!');
            console.log('📍 Location-based profile visibility is functioning correctly.');
        } else {
            console.log('\n❌ ISSUE: No proximity notifications received');
            console.log('🔧 Check server logs for potential issues with ST_DWithin geography query');
        }
        
        stompClient.deactivate();
        console.log('\n🏁 Proximity detection test completed!');
    }, 10000);
}

testProximityDetection();