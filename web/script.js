document.querySelectorAll('a[href^="#"]').forEach(anchor => {

anchor.addEventListener('click', function(e){

e.preventDefault();

document.querySelector(
this.getAttribute('href')
).scrollIntoView({
behavior:'smooth'
});

});

});

window.addEventListener('scroll', () => {

const cards = document.querySelectorAll('.card');

cards.forEach(card => {

const position = card.getBoundingClientRect().top;

if(position < window.innerHeight - 100){

card.style.opacity = "1";
card.style.transform = "translateY(0px)";

}

});

});

// Stopgap until messages are stored: the visitor sends the form from their own email app.
const CONTACT_EMAIL = 'hrishabh@quadengineers.online';

document.querySelector('#contact-form').addEventListener('submit', function(e){

e.preventDefault();

const data = new FormData(this);

const body = `Name: ${data.get('name')}\r\nEmail: ${data.get('email')}\r\n\r\n${data.get('message')}`;

window.location.href = `mailto:${CONTACT_EMAIL}?subject=${encodeURIComponent('Apex Placement Partners inquiry')}&body=${encodeURIComponent(body)}`;

document.querySelector('#contact-status').textContent =
`One more step: press send in your email app. Nothing opened? Write to ${CONTACT_EMAIL}.`;

});
