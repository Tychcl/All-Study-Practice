using System.Net;
using System.Net.Mail;
using Microsoft.AspNetCore.Http;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

namespace Server.Controllers
{
    [Route("api/Verification")]
    [ApiExplorerSettings(GroupName = "v1")]
    public class VerificationEmal : Controller
    {
        [Route("SendCode")]
        [HttpGet]
        public async Task<IActionResult> sendcode(string email)
        {
            try
            {
                string Sender = "Yandex email";
                string SenderOAUTHTOken = "Token";
                //https://mail.yandex.ru/?r=969&uid=1279282984#setup/client
                //https://id.yandex.ru/security/app-passwords?retpath=https%3A%2F%2Fmail.yandex.ru%2F%3Fr%3D969%26uid%3D1279282984&uid=1279282984&scope=mail
                int verificationCode = new Random().Next(100000, 1000000);
                Console.WriteLine(email);
                Console.WriteLine(verificationCode);
                // Настройка SMTP клиента
                using (SmtpClient smtpClient = new SmtpClient("smtp.yandex.ru", 587))
                {
                    smtpClient.EnableSsl = true;
                    smtpClient.UseDefaultCredentials = false;
                    smtpClient.Credentials = new NetworkCredential(Sender, SenderOAUTHTOken);
                    smtpClient.DeliveryMethod = SmtpDeliveryMethod.Network;

                    // Создание письма
                    using (MailMessage mailMessage = new MailMessage())
                    {
                        mailMessage.From = new MailAddress(Sender, "Forgot");
                        mailMessage.To.Add(email);
                        mailMessage.Subject = "Верификация вашей Почты";
                        mailMessage.IsBodyHtml = true;

                        mailMessage.Body = $@"
                    <html>
                    <head>
                        <style>
                            body {{ font-family: Arial, sans-serif; }}
                            .container {{ max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #e0e0e0; border-radius: 8px; }}
                            .code {{ font-size: 24px; font-weight: bold; color: #1a73e8; text-align: center; margin: 20px 0; }}
                            .footer {{ margin-top: 30px; font-size: 12px; color: #5f6368; }}
                        </style>
                    </head>
                    <body>
                        <div class='container'>
                            <h2>Подтверждение вашей Почты</h2>
                            <p>Для Восстановления пароля введите следующий код верификации:</p>
                            <div class='code'>{verificationCode}</div>
                            <p>Если вы не запрашивали этот код, пожалуйста, проигнорируйте это письмо.</p>
                        </div>
                    </body>
                    </html>
                ";

                        // Отправка письма

                        smtpClient.Send(mailMessage);
                        return Ok(new
                        {
                            Success = true,
                            Message = "Код верификации отправлен на вашу почту",
                            Сode = verificationCode,
                            Email = email
                        });
                    }
                }
            }
            catch (SmtpException ex)
            {
                return StatusCode(500, new
                {
                    success = false,
                    message = "Ошибка при отправке письма",
                    error = ex.Message,
                    details = ex.InnerException?.Message
                });
            }
        }
    }
}
