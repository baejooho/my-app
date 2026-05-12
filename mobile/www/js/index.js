// 백엔드 서버 주소 (실제 환경에 맞게 변경하세요)
const BACKEND_URL = 'http://10.0.2.2:8080';

document.addEventListener('deviceready', onDeviceReady, false);

function onDeviceReady() {
    console.log('Running cordova-' + cordova.platformId + '@' + cordova.version);
    document.getElementById('deviceready').classList.add('ready');

    initFCM();
}

function initFCM() {
    if (typeof FCMPlugin === 'undefined') {
        console.warn('FCM 플러그인이 없습니다.');
        return;
    }

    // 알림 권한 요청
    FCMPlugin.requestPermission(function(hasPermission) {
        console.log('알림 권한:', hasPermission);
    });

    // FCM 토큰 발급 및 서버 등록
    FCMPlugin.getToken(function(token) {
        console.log('FCM 토큰:', token);
        registerTokenToServer(token);
    }, function(err) {
        console.error('FCM 토큰 발급 실패:', err);
    });

    // 토큰 갱신 처리
    FCMPlugin.onTokenRefresh(function(token) {
        console.log('FCM 토큰 갱신:', token);
        registerTokenToServer(token);
    });

    // 포그라운드 알림 수신
    FCMPlugin.onNotification(function(data) {
        if (data.wasTapped) {
            // 알림 탭으로 앱 진입
            console.log('알림 탭으로 열림:', JSON.stringify(data));
            handleNotificationTap(data);
        } else {
            // 앱 실행 중 알림 수신
            console.log('포그라운드 알림:', JSON.stringify(data));
            showInAppNotification(data.title, data.body);
        }
    });
}

function registerTokenToServer(token) {
    // elderId는 실제 로그인한 어르신 ID로 교체하세요
    const elderId = getElderIdFromStorage();
    if (!elderId) {
        console.warn('어르신 ID가 없어 FCM 토큰을 서버에 등록할 수 없습니다.');
        return;
    }

    fetch(`${BACKEND_URL}/api/fcm/token/${elderId}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ token: token })
    })
    .then(res => res.json())
    .then(data => console.log('FCM 토큰 서버 등록 성공:', data))
    .catch(err => console.error('FCM 토큰 서버 등록 실패:', err));
}

function getElderIdFromStorage() {
    return localStorage.getItem('elderId');
}

function handleNotificationTap(data) {
    // 알림 탭 시 동작 (필요에 따라 화면 이동 등 구현)
    alert(`[알림] ${data.title}\n${data.body}`);
}

function showInAppNotification(title, body) {
    // 앱 내 알림 표시 (필요에 따라 UI로 교체)
    alert(`[알림] ${title}\n${body}`);
}
