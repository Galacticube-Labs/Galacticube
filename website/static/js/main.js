/* ═══════════════════════════════════════════════════════════
   GALACTICUBE — Twinkling stars + smooth scroll
   ═══════════════════════════════════════════════════════════ */

(function () {
    'use strict';

    // ─── Stars background ───
    const canvas = document.getElementById('stars');
    if (!canvas) return;
    const ctx = canvas.getContext('2d');

    let stars = [];
    const STAR_COUNT = 260;

    function resize() {
        canvas.width = window.innerWidth;
        canvas.height = window.innerHeight;
    }

    function generateStars() {
        stars = [];
        for (let i = 0; i < STAR_COUNT; i++) {
            stars.push({
                x: Math.random() * canvas.width,
                y: Math.random() * canvas.height,
                r: Math.random() * 1.4 + 0.3,
                phase: Math.random() * Math.PI * 2,
                speed: 0.003 + Math.random() * 0.008,
                brightness: 0.4 + Math.random() * 0.6,
                // slight colour tint
                tint: Math.floor(Math.random() * 4)
            });
        }
    }

    function getStarColor(s, alpha) {
        const a = alpha.toFixed(2);
        switch (s.tint) {
            case 1: return `rgba(180,210,255,${a})`;   // blue-ish
            case 2: return `rgba(255,240,180,${a})`;   // warm
            case 3: return `rgba(255,190,140,${a})`;   // orange-ish
            default: return `rgba(240,244,255,${a})`;  // white
        }
    }

    let time = 0;
    function draw() {
        time += 1;
        ctx.clearRect(0, 0, canvas.width, canvas.height);

        for (const s of stars) {
            const twinkle = Math.sin(time * s.speed + s.phase) * 0.35 + 0.65;
            const alpha = s.brightness * twinkle;
            ctx.fillStyle = getStarColor(s, alpha);
            ctx.beginPath();
            ctx.arc(s.x, s.y, s.r, 0, Math.PI * 2);
            ctx.fill();
        }

        requestAnimationFrame(draw);
    }

    window.addEventListener('resize', () => {
        resize();
        generateStars();
    });

    resize();
    generateStars();
    draw();

    // ─── Smooth active nav link ───
    const sections = document.querySelectorAll('section[id]');
    const navLinks = document.querySelectorAll('.nav-links a');

    function updateActiveLink() {
        const scrollY = window.scrollY + 200;
        for (const section of sections) {
            const top = section.offsetTop;
            const height = section.offsetHeight;
            if (scrollY >= top && scrollY < top + height) {
                const id = section.getAttribute('id');
                navLinks.forEach(link => {
                    link.style.color = link.getAttribute('href') === '#' + id
                        ? 'var(--accent)'
                        : '';
                });
            }
        }
    }

    window.addEventListener('scroll', updateActiveLink, { passive: true });
    updateActiveLink();

    // ─── Navbar background on scroll ───
    const navbar = document.querySelector('.navbar');
    window.addEventListener('scroll', () => {
        if (window.scrollY > 50) {
            navbar.style.background = 'rgba(3, 5, 16, 0.95)';
        } else {
            navbar.style.background = 'rgba(3, 5, 16, 0.85)';
        }
    }, { passive: true });

})();
