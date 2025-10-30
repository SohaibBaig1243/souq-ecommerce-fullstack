const nodemailer = require('nodemailer');

const serverSupportMail = 'mardroid.apps@gmail.com';
const serverSupportPassword = process.env.EMAIL_PASSWORD;

const transporter = nodemailer.createTransport({
  service: 'gmail',
  auth: {
    user: serverSupportMail,
    pass: serverSupportPassword
  }
});

function sendOptMail(email, otpCode) {
  const mailOptions = {
    from: `"Souq Support" <${serverSupportMail}>`,
    to: email,
    subject: 'Souq Password Assistance - OTP Code',
    text:
      `To authenticate, please use the following One Time Password (OTP): ${otpCode}\n\n` +
      `Do not share this OTP with anyone.\nSouq takes your account security very seriously.\n` +
      `Souq will never ask you to disclose or verify your password, OTP, or banking information.`
  };

  transporter.sendMail(mailOptions, (error, info) => {
    if (error) {
      console.error('❌ Email send failed:', error);
    } else {
      console.log('✅ Email sent successfully:', info.response);
    }
  });
}

function getRandomInt(min, max) {
  min = Math.ceil(min);
  max = Math.floor(max);
  return Math.floor(Math.random() * (max - min)) + min;
}

module.exports = { sendOptMail, getRandomInt };
