using System;
using System.IO;
using System.Runtime.InteropServices;

namespace APIGigaChatImage.Classes
{
    public class WallpaperSetter
    {
        private const uint SPI_SETDESKWALLPAPER = 0x0014;
        private const uint SPIF_UPDATEINIFILE = 0x01;
        private const uint SPIF_SENDWININICHANGE = 0x02;

        [DllImport("user32.dll", CharSet = CharSet.Unicode, SetLastError = true)]
        [return: MarshalAs(UnmanagedType.Bool)]
        private static extern bool SystemParametersInfo(
            uint uiAction,
            uint uiParam,
            string pvParam,
            uint fWinIni);

        public static void SetWallpaper(string imagePath)
        {
            try
            {
                if (!File.Exists(imagePath))
                {
                    Console.WriteLine($"Ошибка: Файл не найден - {imagePath}");
                    return;
                }
                string fullPath = Path.GetFullPath(imagePath);
                Console.WriteLine($"Установка обоев из файла: {fullPath}");
                FileInfo fileInfo = new FileInfo(fullPath);
                if (fileInfo.Length == 0)
                {
                    Console.WriteLine("Ошибка: Файл пустой (0 байт)");
                    return;
                }
                bool success = SystemParametersInfo(
                    SPI_SETDESKWALLPAPER,
                    0,
                    fullPath,
                    SPIF_UPDATEINIFILE | SPIF_SENDWININICHANGE);

                if (success)
                {
                    Console.Clear();
                    Console.WriteLine($"Обои успешно установлены!");
                    SetWallpaperStyle();
                }
                else
                {
                    int errorCode = Marshal.GetLastWin32Error();
                    SetWallpaperViaRegistry(fullPath);
                }
            }
            catch (Exception ex)
            {
                Console.WriteLine($"Ошибка: {ex.Message}");
            }
        }
        private static void SetWallpaperViaRegistry(string imagePath)
        {
            try
            {
                Microsoft.Win32.RegistryKey key = Microsoft.Win32.Registry.CurrentUser.OpenSubKey(
                    @"Control Panel\Desktop", true);

                if (key != null)
                {
                    key.SetValue("Wallpaper", imagePath);
                    key.SetValue("WallpaperStyle", "2");
                    key.SetValue("TileWallpaper", "0");
                    SystemParametersInfo(SPI_SETDESKWALLPAPER, 0, imagePath,
                        SPIF_UPDATEINIFILE | SPIF_SENDWININICHANGE);
                    Console.Clear();
                    Console.WriteLine("Обои установлены");
                }
            }
            catch (Exception ex)
            {
                Console.WriteLine($"Ошибка: {ex.Message}");
            }
        }

        private static void SetWallpaperStyle(int style = 2) 
        {
            try
            {
                Microsoft.Win32.RegistryKey key = Microsoft.Win32.Registry.CurrentUser.OpenSubKey(
                    @"Control Panel\Desktop", true);

                if (key != null)
                {
                    switch (style)
                    {
                        case 0: 
                            key.SetValue("WallpaperStyle", "2");
                            key.SetValue("TileWallpaper", "0");
                            break;
                        case 1: 
                            key.SetValue("WallpaperStyle", "1");
                            key.SetValue("TileWallpaper", "0");
                            break;
                        case 2: 
                            key.SetValue("WallpaperStyle", "1");
                            key.SetValue("TileWallpaper", "1");
                            break;
                    }
                }
            }
            catch { }
        }
    }
}