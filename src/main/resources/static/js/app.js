
const observerOptions = {
    threshold: 0.1,
};

const observer = new IntersectionObserver((entries) => {
    entries.forEach((entry) => {
        if (entry.isIntersecting) {
            entry.target.classList.add('visible');

            // Ya no necesitamos observar este elemento.
            observer.unobserve(entry.target);
        }
    });
}, observerOptions);

document.querySelectorAll('.fade-in').forEach((element) => {
    observer.observe(element);
});


// ======================================
// FORMULARIO DE CONTACTO
// ======================================

const contactForm = document.getElementById('contact-form');

if (contactForm) {
    const respuesta = document.getElementById('respuesta');
    const button = contactForm.querySelector('button[type="submit"]');

    const contactUrl = contactForm.dataset.contactUrl;

    const csrfToken = document.querySelector(
        'meta[name="_csrf"]'
    )?.content;

    const csrfHeader = document.querySelector(
        'meta[name="_csrf_header"]'
    )?.content;

    const fields = {
        name: document.getElementById('contact-name'),
        email: document.getElementById('contact-email'),
        message: document.getElementById('contact-message'),
    };

    const clearErrors = () => {
        document.querySelectorAll('.field-error').forEach((error) => {
            error.textContent = '';
        });

        Object.values(fields).forEach((field) => {
            field.removeAttribute('aria-invalid');
        });
    };

    const showErrors = (errors) => {
        clearErrors();

        Object.entries(errors).forEach(([field, messages]) => {
            const input = fields[field];
            const errorElement = document.getElementById(`${field}-error`);

            if (input && errorElement) {
                errorElement.textContent = Array.isArray(messages)
                    ? messages[0]
                    : messages;

                input.setAttribute('aria-invalid', 'true');
            }
        });
    };

    contactForm.addEventListener('submit', async (event) => {
        event.preventDefault();

        clearErrors();

        // Validación nativa del navegador.
        if (!contactForm.reportValidity()) {
            return;
        }

        button.disabled = true;
        respuesta.textContent = 'Enviando...';

        try {
            const headers = {
                'Accept': 'application/json',
            };

            if (csrfToken && csrfHeader) {
                headers[csrfHeader] = csrfToken;
            }

            const response = await fetch(contactUrl, {
                method: 'POST',
                headers,
                body: new FormData(contactForm),
            });

            // Evitamos errores si el servidor devuelve una respuesta vacía.
            const result = await response.json().catch(() => ({}));

            if (response.ok) {
                respuesta.textContent =
                    result.message ?? 'Mensaje enviado correctamente.';

                contactForm.reset();
                clearErrors();

                return;
            }

            if (response.status === 400 || response.status === 422) {
                if (result.errors) {
                    showErrors(result.errors);
                    respuesta.textContent =
                        'Revisa los campos indicados.';
                } else {
                    respuesta.textContent =
                        result.message ?? 'Los datos enviados no son válidos.';
                }

                return;
            }

            if (response.status === 429) {
                respuesta.textContent =
                    result.message ??
                    'Has enviado demasiados mensajes. Inténtalo más tarde.';

                return;
            }

            if (response.status === 403) {
                respuesta.textContent =
                    'La sesión o el token de seguridad han caducado. Recarga la página.';

                return;
            }

            respuesta.textContent =
                result.message ?? 'No se pudo enviar el mensaje.';

        } catch (error) {
            console.error('Error al enviar el formulario:', error);

            respuesta.textContent =
                'No se ha podido enviar el mensaje. Comprueba tu conexión.';

        } finally {
            button.disabled = false;
        }
    });
}
