// Prevent back/forward cache for protected pages
window.addEventListener('pageshow', function(event) {
    if (event.persisted || (window.performance && window.performance.navigation.type == 2)) {
        // Page was loaded from cache (back/forward button)
        window.location.reload(true);
    }
});

// Setting Cache-Control headers via meta tags as a fallback (server side is preferred)
const metaCache = document.createElement('meta');
metaCache.httpEquiv = 'Cache-Control';
metaCache.content = 'no-cache, no-store, must-revalidate';
document.head.appendChild(metaCache);

const metaPragma = document.createElement('meta');
metaPragma.httpEquiv = 'Pragma';
metaPragma.content = 'no-cache';
document.head.appendChild(metaPragma);

const metaExpires = document.createElement('meta');
metaExpires.httpEquiv = 'Expires';
metaExpires.content = '0';
document.head.appendChild(metaExpires);
