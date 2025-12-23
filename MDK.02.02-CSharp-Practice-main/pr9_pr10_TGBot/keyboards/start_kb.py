
from aiogram.types import InlineKeyboardMarkup, InlineKeyboardButton, KeyboardButton, ReplyKeyboardMarkup
from create_bot import admins, creator

def task():
    kb_list = [
        [KeyboardButton(text="Таски📋")],
        [KeyboardButton(text="Обычная➕"), KeyboardButton(text="Повторка➕")],
        [KeyboardButton(text="Удалить все☠")],
        [KeyboardButton(text="Нейросеть🧠")]
    ]
    keyboard = ReplyKeyboardMarkup(
        keyboard=kb_list,
        resize_keyboard=True,
        one_time_keyboard=True,
        input_field_placeholder="Управление тасками:"
    )
    return keyboard

def neiro_start():
    kb_list = [
        [KeyboardButton(text="Запуск⏩")],
        [KeyboardButton(text="Пусть сами болтают👀")],
        [KeyboardButton(text="Таски📄")]
    ]
    keyboard = ReplyKeyboardMarkup(
        keyboard=kb_list,
        resize_keyboard=True,
        one_time_keyboard=True,
        input_field_placeholder="Управление нейронками:"
    )
    return keyboard

def neiro_stop():
    kb_list = [
        [KeyboardButton(text="Стоп🛑")]
    ]
    keyboard = ReplyKeyboardMarkup(
        keyboard=kb_list,
        resize_keyboard=True,
        one_time_keyboard=True,
        input_field_placeholder="Управление нейронками:"
    )
    return keyboard

def main_kb(mes):
    kb_list = [
        [KeyboardButton(text="Таски📄")],
        [KeyboardButton(text="Нейросеть🧠")]
    ]
    keyboard = ReplyKeyboardMarkup(
        keyboard=kb_list,
        resize_keyboard=True,
        one_time_keyboard=True,
        input_field_placeholder="Управление тасками:"
    )
    return keyboard

def inline_kb(id):
    inline_kb_list = [
        [InlineKeyboardButton(text="Удалить❌", callback_data="delete|"+str(id))]
    ]
    return InlineKeyboardMarkup(inline_keyboard=inline_kb_list)

def inline_cancel():
    inline_kb_list = [
        [InlineKeyboardButton(text="Отмена❌", callback_data="cancel")]
    ]
    return InlineKeyboardMarkup(inline_keyboard=inline_kb_list)