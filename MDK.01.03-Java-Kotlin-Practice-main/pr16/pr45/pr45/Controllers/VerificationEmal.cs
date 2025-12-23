using System.Net;
using System.Net.Mail;
using Microsoft.AspNetCore.Http;
using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;

namespace pr45.Controllers
{
    [Route("api/Verification")]
    [ApiExplorerSettings(GroupName = "v1")]
    public class VerificationEmal : Controller
    {
        [Route("SendCode")]
        [HttpGet]
        public async Task<IActionResult> sendcode(string email)
        {
            SmtpClient Smtp = new SmtpClient("smtp.yandex.ru", 25);
            Smtp.Credentials = new NetworkCredential("IllHllI@yandex.ru", "f1l1n.TQ5");
            MailMessage Message = new MailMessage();
            Message.From = new MailAddress("IllHllI@yandex.ru");
            Message.To.Add(new MailAddress(email));
            Message.Subject = "Верификация";
            Random rnd = new Random();
            int r = rnd.Next(100000, 1000000);
            Message.Body = r.ToString();

            try
            {
                Smtp.Send(Message);
                return Ok(r);
            }
            catch (SmtpException e)
            {
                return StatusCode(500, e.Message);
            }
        }
    }
}
