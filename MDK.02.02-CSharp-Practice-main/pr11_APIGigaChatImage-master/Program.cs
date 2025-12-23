using System;
using System.Collections.Generic;
using System.IO;
using System.Linq;
using System.Net.Http;
using System.Net.Security;
using System.Text;
using System.Threading.Tasks;
using APIGigaChatImage.Classes;
using APIGigaChatImage.Models.Response;
using Newtonsoft.Json;

namespace APIGigaChatImage
{
    internal class Program
    {
        static string ClientId = "019b2e6d-de43-7ee5-bcd2-5b179fadb3bc";
        static string AuthorizationKey = "MDE5YjJlNmQtZGU0My03ZWU1LWJjZDItNWIxNzlmYWRiM2JjOmVjMDQyNWVlLWY4M2ItNDhmMC1iNmIxLTYyZjhmN2ZjYzU3NA==";

        public static async Task<string> GetToken(string rqUID, string bearer)
        {
            string ReturnToken = null;
            string Url = "https://ngw.devices.sberbank.ru:9443/api/v2/oauth";

            try
            {
                using (HttpClientHandler Handler = new HttpClientHandler())
                {
                    Handler.ServerCertificateCustomValidationCallback = (message, cert, chain, sslPolicyErrors) => true;

                    using (HttpClient Client = new HttpClient(Handler))
                    {
                        Client.Timeout = TimeSpan.FromSeconds(30);

                        HttpRequestMessage Request = new HttpRequestMessage(HttpMethod.Post, Url);

                        Request.Headers.Add("Accept", "application/json");
                        Request.Headers.Add("RqUID", rqUID);
                        Request.Headers.Add("Authorization", $"Bearer {bearer}");

                        var Data = new List<KeyValuePair<string, string>>{
                            new KeyValuePair<string, string>("scope", "GIGACHAT_API_PERS")
                        };

                        Request.Content = new FormUrlEncodedContent(Data);

                      
                        HttpResponseMessage Response = await Client.SendAsync(Request);
                        

                        if (Response.IsSuccessStatusCode)
                        {
                            string ResponseContent = await Response.Content.ReadAsStringAsync();
                            

                            ResponseToken Token = JsonConvert.DeserializeObject<ResponseToken>(ResponseContent);
                            ReturnToken = Token.access_token;
                        }
                        else
                        {
                            string errorContent = await Response.Content.ReadAsStringAsync();
                            Console.WriteLine($"Ошибка при получении токена: {Response.StatusCode}");
                            Console.WriteLine($"Тело ошибки: {errorContent}");
                        }
                    }
                }
            }
            catch (TaskCanceledException)
            {
               
            }
            catch (Exception ex)
            {
               
            }

            return ReturnToken;
        }

        public static async Task<string> GenerateImage(string token, string prompt)
        {
            string fileId = null;
            string url = "https://gigachat.devices.sberbank.ru/api/v1/chat/completions";

            try
            {
                using (HttpClientHandler Handler = new HttpClientHandler())
                {
                    Handler.ServerCertificateCustomValidationCallback = (message, cert, chain, sslPolicyErrors) => true;

                    using (HttpClient Client = new HttpClient(Handler))
                    {
                        Client.Timeout = TimeSpan.FromSeconds(180);

                        HttpRequestMessage Request = new HttpRequestMessage(HttpMethod.Post, url);

                        Request.Headers.Add("Accept", "application/json");
                        Request.Headers.Add("Authorization", $"Bearer {token}");

                        var requestBody = new
                        {
                            model = "GigaChat",
                            messages = new[]
                            {
                                new
                                {
                                    role = "system",
                                    content = "Ты — Василий Кандинский"
                                },
                                new
                                {
                                    role = "user",
                                    content = prompt
                                }
                            },
                            function_call = "auto"
                        };

                        string jsonBody = JsonConvert.SerializeObject(requestBody);

                        Request.Content = new StringContent(jsonBody, Encoding.UTF8, "application/json");

                        HttpResponseMessage Response = await Client.SendAsync(Request);
                      

                        if (Response.IsSuccessStatusCode)
                        {
                            string responseContent = await Response.Content.ReadAsStringAsync();

                            dynamic response = JsonConvert.DeserializeObject(responseContent);

                            if (response.choices != null && response.choices.Count > 0)
                            {
                                string apiContent = response.choices[0].message.content;
                                Console.WriteLine($"Ответ : {apiContent}");

                                if (!string.IsNullOrEmpty(apiContent) && apiContent.Contains("img src="))
                                {
                                    int startIndex = apiContent.IndexOf("src=\"") + 5;
                                    int endIndex = apiContent.IndexOf("\"", startIndex);

                                    if (startIndex >= 5 && endIndex > startIndex)
                                    {
                                        fileId = apiContent.Substring(startIndex, endIndex - startIndex);
                                       
                                    }
                                    else
                                    {
                                        Console.WriteLine("Ошибка формата ответа");
                                    }
                                }
                                else
                                {
                                    Console.WriteLine("Ошибка ответа");
                                }
                            }
                        }
                        else
                        {
                            string errorContent = await Response.Content.ReadAsStringAsync();
                            Console.WriteLine($"статус: {Response.StatusCode}");
                            Console.WriteLine($"Сообщение: {errorContent}");
                        }
                    }
                }
            }
            catch (TaskCanceledException)
            {
                Console.WriteLine("Время вышло");
            }
            catch (Exception ex)
            {
                Console.WriteLine($"Ошибка: {ex.Message}");
            }

            return fileId;
        }

        public static async Task<string> DownloadImage(string token, string fileId, string outputFileName = "downloaded_image.jpg")
        {
            string resultMessage = null;

            if (string.IsNullOrEmpty(fileId))
            {
                return "Ошибка: file_id пустой или null";
            }

            string url = $"https://gigachat.devices.sberbank.ru/api/v1/files/{fileId}/content";

            try
            {
                using (HttpClientHandler Handler = new HttpClientHandler())
                {
                    Handler.ServerCertificateCustomValidationCallback = (message, cert, chain, sslPolicyErrors) => true;

                    using (HttpClient Client = new HttpClient(Handler))
                    {
                        Client.Timeout = TimeSpan.FromSeconds(60);

                        HttpRequestMessage Request = new HttpRequestMessage(HttpMethod.Get, url);

                        Request.Headers.Add("Accept", "application/jpg");
                        Request.Headers.Add("Authorization", $"Bearer {token}");

                        HttpResponseMessage Response = await Client.SendAsync(Request);
                      

                        if (Response.IsSuccessStatusCode)
                        {
                            try
                            {
                                byte[] imageData = await Response.Content.ReadAsByteArrayAsync();

                                File.WriteAllBytes(outputFileName, imageData);

                                //resultMessage = $"Изображение успешно сохранено: {outputFileName} ({imageData.Length} байт)";

                                if (File.Exists(outputFileName))
                                {
                                    FileInfo fileInfo = new FileInfo(outputFileName);
                                    Console.WriteLine($"Полный путь к файлу: {fileInfo.FullName}");
                                }
                            }
                            catch (Exception ex)
                            {
                                resultMessage = $"Ошибка: {ex.Message}";
                            }
                        }
                        else
                        {
                            string errorContent = await Response.Content.ReadAsStringAsync();
                            resultMessage = $"Ошибка: {errorContent}";
                        }
                    }
                }
            }
            catch (TaskCanceledException)
            {
                resultMessage = "ВРемя вышло";
            }
            catch (Exception ex)
            {
                resultMessage = $"Ошибка: {ex.Message}";
            }

            return resultMessage;
        }

        static async Task Main(string[] args)
        {
            try
            {
                Console.InputEncoding = System.Text.Encoding.GetEncoding("utf-16");
                string Token = await GetToken(ClientId, AuthorizationKey);

                if (!string.IsNullOrEmpty(Token))
                {
                   
                    List<string> downloadedImages = new List<string>();

                    bool continueGeneration = true;

                    while (continueGeneration)
                    {
                        Console.WriteLine("/gen - Сгенерировать новое изображение");
                        if (downloadedImages.Count > 0)
                        {
                            Console.WriteLine("/set - Установить одно из скачанных изображений как обои");
                        }
                        Console.Write("\n");
                        string choice = Console.ReadLine();

                        if (choice == "/gen")
                        {
                            Console.Write("Запрос: ");

                            string prompt = Console.ReadLine();

                            if (string.IsNullOrWhiteSpace(prompt))
                            {
                                Console.WriteLine("Пустой запрос");
                                continue;
                            }

                            Console.WriteLine($"\n3. Генерация изображения по запросу: '{prompt}'");
                            string fileId = await GenerateImage(Token, prompt);

                            if (!string.IsNullOrEmpty(fileId))
                            {
                                string safePrompt = string.Join("_", prompt.Split(Path.GetInvalidFileNameChars()));
                                if (safePrompt.Length > 50) safePrompt = safePrompt.Substring(0, 50);
                                string fileName = $"{safePrompt}_{DateTime.Now:yyyyMMdd_HHmmss}.jpg";
                                Console.Clear();
                                string downloadResult = await DownloadImage(Token, fileId, fileName);

                                if (File.Exists(fileName))
                                {
                                    downloadedImages.Add(fileName);
                                }
                            }
                            else
                            {
                                Console.WriteLine("\nЧето беда");
                            }
                        }
                        else if (choice == "/set" && downloadedImages.Count > 0)
                        {
                            Console.WriteLine("Выберите изображение для установки как обои:");

                            for (int i = 0; i < downloadedImages.Count; i++)
                            {
                                FileInfo fileInfo = new FileInfo(downloadedImages[i]);
                                Console.WriteLine($"{i + 1} - {fileInfo.Name} ({fileInfo.CreationTime:HH:mm:ss})");
                            }

                            Console.Write($"Выберите (1-{downloadedImages.Count}) или 0 для отмены: ");

                            if (int.TryParse(Console.ReadLine(), out int imageChoice) &&
                                imageChoice > 0 && imageChoice <= downloadedImages.Count)
                            {
                                string selectedImage = downloadedImages[imageChoice - 1];
                                WallpaperSetter.SetWallpaper(selectedImage);
                            }
                            else if (imageChoice != 0)
                            {
                                Console.WriteLine("Неверный выбор.");
                            }
                        }
                        else
                        {
                            Console.WriteLine("Неверный выбор. Попробуйте снова.");
                        }
                    }
                }
                else
                {
                    Console.WriteLine("\nНе удалось получить токен авторизации. Проверьте ключи доступа.");
                }
            }
            catch (Exception ex)
            {
                Console.WriteLine($"\nНеобработанное исключение: {ex.Message}");
            }
            Console.ReadKey();
        }
    }
}