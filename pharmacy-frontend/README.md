# Pharmacy Management System - Frontend

React SPA приложение для системы управления аптекой.

## Требования

- Node.js 18+
- npm 9+

## Структура проекта

```
src/
├── components/       # Переиспользуемые компоненты
├── pages/           # Страницы приложения
├── stores/          # Zustand store'ы (состояние)
├── services/        # API сервисы
├── types/           # TypeScript типы
├── utils/           # Утилиты
├── hooks/           # Custom React hooks
├── App.tsx          # Главный компонент
└── main.tsx         # Entry point

public/             # Статические файлы
dist/               # Build output
```

## Установка

```bash
npm install
```

## Запуск в режиме разработки

```bash
npm run dev
```

Приложение откроется по адресу: `http://localhost:3000`

## Сборка для продакшена

```bash
npm run build
```

## Лinting

```bash
npm run lint
```

## Состояние приложения (Store)

### AuthStore
```typescript
{
  isAuthenticated: boolean
  user: User | null
  token: string | null
  login: (email, token, user) => void
  logout: () => void
}
```

## Основные компоненты (будут реализованы)

- `Navbar` - Навигация
- `DrugList` - Список лекарств
- `InventoryTable` - Таблица запасов
- `OrderForm` - Форма заказа
- `LoginForm` - Форма входа

## Подключение к Backend API

Backend API работает на `http://localhost:8080/api`

Vite автоматически проксирует `/api` запросы к backend (смотри `vite.config.ts`)

## Технологии

- **React 18** - UI фреймворк
- **TypeScript 5** - Типизация
- **Vite 5** - Build tool
- **React Router 6** - Навигация
- **Zustand** - State management
- **Tailwind CSS** - Стили
- **Axios** - HTTP клиент
- **React Hook Form** - Управление формами
- **Zod** - Валидация
- **STOMP** - WebSocket клиент

## Environment переменные

Создать файл `.env.local`:

```env
VITE_API_URL=http://localhost:8080/api
VITE_WS_URL=ws://localhost:8080/ws
```

## Next Steps (Этап 3)

- [ ] Создать компоненты для каждой страницы
- [ ] Реализовать API сервисы
- [ ] Добавить WebSocket функциональность
- [ ] Настроить OAuth интеграцию
- [ ] Написать тесты
- [ ] Настроить CI/CD
