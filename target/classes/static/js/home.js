
window.addEventListener("DOMContentLoaded", () => {
    gsap.from(".hero-section h1", {
        y: 50,
        opacity: 0,
        duration: 1,
        ease: "power3.out"
    });

    gsap.from(".hero-section .btn", {
        scale: 0.8,
        opacity: 0,
        delay: 0.5,
        duration: 0.6,
        ease: "bounce.out"
    });

    gsap.from(".card", {
        opacity: 0,
        y: 50,
        stagger: 0.2,
        duration: 0.8,
        scrollTrigger: {
            trigger: ".card",
            start: "top 80%"
        }
    });
});


    document.addEventListener("DOMContentLoaded", function () {
        const alertButtons = document.querySelectorAll('.show-login-alert');

        alertButtons.forEach(button => {
            button.addEventListener('click', function () {
                const container = button.closest('div');
                const alert = container.querySelector('.login-alert');
                alert.classList.remove('d-none');

                setTimeout(() => {
                    alert.classList.add('d-none');
                }, 3000);
            });
        });
    });

