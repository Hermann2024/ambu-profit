# ProfitAmbu Frontend - Design System & Components

## 🎨 Design System

### Color Palette
```
Primary: #667eea (Purple)
Secondary: #764ba2 (Dark Purple)
Accent: #f093fb (Pink)

Success: #22c55e (Green)
Warning: #f59e0b (Amber)
Danger: #ef4444 (Red)
Info: #3b82f6 (Blue)
```

### Components Library

#### **Atomic Components** (`/components/ui`)

1. **Button**
   - Variants: primary, secondary, outline, danger
   - Sizes: sm, md, lg
   - States: loading, disabled
   ```tsx
   <Button variant="primary" size="md" loading={false}>
     Click me
   </Button>
   ```

2. **Card**
   - Glassmorphism effect
   - Optional hover animation
   ```tsx
   <Card hover={true}>
     Card content
   </Card>
   ```

3. **Input**
   - With label & error states
   - Optional icon
   ```tsx
   <Input 
     label="Email"
     placeholder="user@example.com"
     error={error}
     icon={Icons.mail}
   />
   ```

4. **Badge**
   - Variants: success, warning, danger, info
   ```tsx
   <Badge variant="success">Active</Badge>
   ```

5. **Stat**
   - KPI card with icon & trend
   ```tsx
   <Stat 
     label="Revenue"
     value="$2,340"
     icon="💰"
     trend="up"
     trendValue="+8.4%"
   />
   ```

6. **DataTable**
   - Animated rows
   - Custom column rendering
   ```tsx
   <DataTable 
     columns={[...]}
     data={data}
     loading={false}
   />
   ```

### Utils & Hooks

#### **Toast System**
```tsx
const toast = useToast();
toast.success("Action completed!");
toast.error("Something went wrong");
toast.warning("Be careful");
toast.info("FYI: This is informational");
```

#### **WebSocket Hook**
```tsx
const { data, connected, error } = useWebSocket("ws://api.example.com");
```

#### **Icons System**
```tsx
import { Icons } from "@/lib/icons";
<span>{Icons.success}</span>
```

### Layout & Spacing

- `xs`: 0.25rem
- `sm`: 0.5rem
- `md`: 1rem
- `lg`: 1.5rem
- `xl`: 2rem
- `2xl`: 3rem

### Animations

- Fast: 150ms
- Normal: 300ms
- Slow: 500ms

All using Framer Motion for smooth transitions.

## 📱 Responsive Design

- Mobile-first approach
- Breakpoints: sm (640px), md (768px), lg (1024px), xl (1280px)
- Flexbox & Grid layouts
- Touch-friendly buttons (min 44px)

## ♿ Accessibility

- ARIA labels on interactive elements
- Semantic HTML
- Focus states on all buttons
- Color contrast ≥ 4.5:1
- Keyboard navigation support

## 🚀 Performance

- Code splitting by route
- Image optimization
- CSS-in-JS optimized
- Memoization on expensive components
- Lazy loading of data tables

## 📚 Usage Example

```tsx
import { Button, Card, Input, Badge, Stat } from "@/components/ui";
import { DataTable } from "@/components/ui/data-table";
import { useToast } from "@/lib/toast";

export function MyComponent() {
  const toast = useToast();

  return (
    <Card>
      <Input 
        label="Name" 
        placeholder="Enter name"
      />
      <Button 
        variant="primary"
        onClick={() => toast.success("Saved!")}
      >
        Save
      </Button>
      <Badge variant="info">Info</Badge>
      <Stat label="Count" value="42" />
    </Card>
  );
}
```

## 🎯 Status: ✅ PRODUCTION-GRADE v2.0