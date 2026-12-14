"""Local desktop UI; only the explicit Apply button changes mod resources."""
from pathlib import Path
import os
import queue
import sys
import threading
import tkinter as tk
from tkinter import ttk, messagebox, filedialog, colorchooser
from PIL import Image, ImageTk, ImageSequence

import engine


class Studio:
    def __init__(self, root):
        self.root = root
        root.title('Ateliê de Texturas · Metallurgia')
        root.geometry('1180x810')
        root.minsize(970, 720)
        root.configure(bg='#121b29')
        style = ttk.Style(root)
        style.theme_use('clam')
        style.configure('.', background='#182436', foreground='#e8edf5', font=('Segoe UI', 10))
        style.configure('TFrame', background='#182436')
        style.configure('TLabel', background='#182436', foreground='#e8edf5')
        style.configure('TButton', padding=(12, 8), background='#304965')
        style.configure('TCheckbutton', background='#182436')
        style.configure('TCombobox', fieldbackground='#e8edf5', foreground='#132036')
        style.configure('Title.TLabel', font=('Segoe UI Semibold', 22))
        style.configure('Note.TLabel', foreground='#a9b9ce')
        self.messages = queue.Queue()
        self.cancel = threading.Event()
        self.busy = False
        self.closing = False
        self.manifest = None
        self.frames = []
        self.animation_token = 0
        self.data = engine.catalog()
        self.weapon_keys = self.data['weapons']
        self.weapon_names = [engine.LABELS.get(k, k) for k in self.weapon_keys]
        self.preset_keys = list(engine.PRESETS)
        self.materials = self.data['materials']
        self.accent = None
        self.build()
        self.root.after(100, self.poll)
        root.protocol('WM_DELETE_WINDOW', self.close)

    def build(self):
        header = ttk.Frame(self.root, padding=20)
        header.pack(fill='x')
        ttk.Label(header, text='Ateliê de Texturas', style='Title.TLabel').pack(anchor='w')
        ttk.Label(header, text='Armas fantasy · paletas por minério · pixels Minecraft', style='Note.TLabel').pack(anchor='w', pady=(5, 0))
        body = ttk.Frame(self.root, padding=(16, 0, 16, 12))
        body.pack(fill='both', expand=True)
        sidebar = ttk.Frame(body, width=310)
        sidebar.pack(side='left', fill='y', padx=(0, 14))
        sidebar.pack_propagate(False)
        actions = ttk.Frame(sidebar, padding=(8, 4))
        actions.pack(side='bottom', fill='x')
        scroll = ttk.Scrollbar(sidebar, orient='vertical')
        scroll.pack(side='right', fill='y')
        canvas = tk.Canvas(sidebar, background='#182436', highlightthickness=0,
                           yscrollcommand=scroll.set)
        canvas.pack(fill='both', expand=True)
        scroll.configure(command=canvas.yview)
        left = ttk.Frame(canvas, padding=10)
        window = canvas.create_window((0, 0), window=left, anchor='nw')
        left.bind('<Configure>', lambda event: canvas.configure(scrollregion=canvas.bbox('all')))
        canvas.bind('<Configure>', lambda event: canvas.itemconfigure(window, width=event.width))
        canvas.bind('<MouseWheel>', lambda event: canvas.yview_scroll(int(-event.delta/120), 'units'))
        ttk.Label(left, text='Arma').pack(anchor='w')
        self.weapon = ttk.Combobox(left, state='readonly', values=self.weapon_names)
        self.weapon.set(engine.LABELS.get('katana', 'Katana'))
        self.weapon.pack(fill='x', pady=(3, 12))
        ttk.Label(left, text='Minérios · Ctrl/Shift: múltipla seleção').pack(anchor='w')
        self.list = tk.Listbox(left, selectmode='extended', exportselection=False, height=9,
                               bg='#111c2c', fg='#e5edf9', selectbackground='#347b9a',
                               highlightthickness=0, borderwidth=0, font=('Segoe UI', 10))
        for material in self.materials:
            self.list.insert('end', material['name'])
        self.list.selection_set(next(i for i, m in enumerate(self.materials) if m['id'] == 'iron'))
        self.list.pack(fill='x', pady=5)
        ttk.Button(left, text='Selecionar todos os minérios', command=lambda: self.list.selection_set(0, 'end')).pack(fill='x', pady=(0, 12))
        ttk.Label(left, text='Acabamento').pack(anchor='w')
        self.preset = ttk.Combobox(left, state='readonly', values=[p['name'] for p in engine.PRESETS.values()])
        self.preset.current(1)
        self.preset.pack(fill='x', pady=(3, 10))
        row = ttk.Frame(left)
        row.pack(fill='x')
        ttk.Label(row, text='Animação').pack(side='left')
        self.animation = ttk.Combobox(row, state='readonly', width=14, values=('Por material', 'Ligada', 'Desligada'))
        self.animation.current(0)
        self.animation.pack(side='right')
        row = ttk.Frame(left)
        row.pack(fill='x', pady=8)
        ttk.Label(row, text='Ticks por quadro').pack(side='left')
        self.ticks = tk.IntVar(value=8)
        ttk.Spinbox(row, from_=1, to=40, textvariable=self.ticks, width=8).pack(side='right')
        row = ttk.Frame(left)
        row.pack(fill='x', pady=4)
        ttk.Label(row, text='Opacidade do cristal').pack(side='left')
        self.alpha = tk.IntVar(value=228)
        ttk.Spinbox(row, from_=32, to=255, textvariable=self.alpha, width=8).pack(side='right')
        self.pbr = tk.BooleanVar(value=True)
        ttk.Checkbutton(left, text='Mapas para shaders (PBR)', variable=self.pbr).pack(anchor='w', pady=5)
        row = ttk.Frame(left)
        row.pack(fill='x', pady=4)
        ttk.Label(row, text='Brilho PBR').pack(side='left')
        self.emission = ttk.Combobox(row, state='readonly', width=14, values=('Por material', 'Ligado', 'Desligado'))
        self.emission.current(0)
        self.emission.pack(side='right')
        ttk.Button(left, text='Cor de destaque…', command=self.choose_color).pack(fill='x', pady=(8, 3))
        self.color_label = ttk.Label(left, text='Paleta original do minério', style='Note.TLabel')
        self.color_label.pack(anchor='w')
        self.generate_button = ttk.Button(actions, text='Gerar prévias e pacote', command=self.generate)
        self.generate_button.pack(fill='x', pady=(14, 4))
        self.cancel_button = ttk.Button(actions, text='Cancelar geração', command=self.cancel.set, state='disabled')
        self.cancel_button.pack(fill='x')

        right = ttk.Frame(body)
        right.pack(side='left', fill='both', expand=True)
        self.tabs = ttk.Notebook(right)
        self.tabs.pack(fill='both', expand=True)
        self.image_labels = []
        for title in ('Arma em 3D', 'Atlas em pixels', 'Animação do atlas'):
            tab = ttk.Frame(self.tabs)
            label = ttk.Label(tab, text='Escolha os materiais e gere uma prévia.', anchor='center')
            label.pack(fill='both', expand=True)
            self.tabs.add(tab, text=title)
            self.image_labels.append(label)
        self.results = ttk.Combobox(right, state='readonly')
        self.results.pack(fill='x', pady=(12, 6))
        self.results.bind('<<ComboboxSelected>>', lambda event: self.show_preview())
        buttons = ttk.Frame(right)
        buttons.pack(fill='x')
        self.open_button = ttk.Button(buttons, text='Abrir pasta / pacote ZIP', command=self.open_output, state='disabled')
        self.open_button.pack(side='left')
        self.apply_button = ttk.Button(buttons, text='Aplicar no projeto…', command=self.apply, state='disabled')
        self.apply_button.pack(side='left', padx=8)
        ttk.Button(buttons, text='Restaurar backup…', command=self.restore).pack(side='right')
        ttk.Label(right, text='A prévia não altera o mod. Aplicar cria um backup. Os modelos e as pegadas são preservados.',
                  style='Note.TLabel', wraplength=690).pack(anchor='w', pady=(10, 0))
        footer = ttk.Frame(self.root, padding=(20, 10))
        footer.pack(fill='x')
        self.status = tk.StringVar(value='Pronto · arquivos gerados em work/weapon_textures/exports')
        ttk.Label(footer, textvariable=self.status, style='Note.TLabel').pack(anchor='w')
        self.progress = ttk.Progressbar(footer)
        self.progress.pack(fill='x', pady=(5, 0))

    def choose_color(self):
        color = colorchooser.askcolor(title='Destaque das inscrições e guarnições', parent=self.root)[1]
        if color:
            self.accent = color
            self.color_label.configure(text=color)

    def generate(self):
        if self.busy:
            return
        materials = [self.materials[i]['id'] for i in self.list.curselection()]
        if not materials:
            messagebox.showinfo('Escolha um minério', 'Selecione ao menos um material.', parent=self.root)
            return
        try:
            config = engine.options(dict(preset=self.preset_keys[self.preset.current()],
                                         animation=('auto', 'on', 'off')[self.animation.current()],
                                         emission=('auto', 'on', 'off')[self.emission.current()],
                                         frametime=self.ticks.get(), crystal_alpha=self.alpha.get(),
                                         pbr=self.pbr.get(), accent=self.accent))
        except (ValueError, tk.TclError) as exc:
            messagebox.showerror('Opções inválidas', str(exc), parent=self.root)
            return
        kind = self.weapon_keys[self.weapon.current()]
        self.busy = True
        self.cancel.clear()
        self.generate_button.configure(state='disabled')
        self.cancel_button.configure(state='normal')
        self.apply_button.configure(state='disabled')
        self.open_button.configure(state='disabled')
        self.status.set('Preparando atlas e validando UVs…')

        def worker():
            try:
                path = engine.generate(materials, [kind], config=config, cancel=self.cancel,
                                       progress=lambda done, total, text: self.messages.put(('progress', (done, total, text))))
                self.messages.put(('done', path))
            except Exception as exc:
                self.messages.put(('error', str(exc)))
        threading.Thread(target=worker, daemon=True).start()

    def poll(self):
        try:
            while True:
                kind, value = self.messages.get_nowait()
                if kind == 'progress':
                    done, total, text = value
                    self.progress.configure(maximum=total, value=done)
                    self.status.set(f'{done}/{total} · {text}')
                else:
                    self.busy = False
                    self.generate_button.configure(state='normal')
                    self.cancel_button.configure(state='disabled')
                    if kind == 'done':
                        self.manifest = Path(value)
                        manifest = engine.read(value)
                        self.preview_items = manifest['previews']
                        names = {m['id']: m['name'] for m in self.materials}
                        self.results.configure(values=[names[p['material']] + ' · ' + engine.LABELS.get(p['weapon'], p['weapon']) for p in self.preview_items])
                        self.results.current(0)
                        self.open_button.configure(state='normal')
                        self.apply_button.configure(state='normal')
                        self.status.set(f'Concluído · {manifest["generated_states"]} atlas · pacote ZIP pronto')
                        self.show_preview()
                    else:
                        self.status.set(value)
                        if not self.closing:
                            messagebox.showerror('Geração interrompida', value, parent=self.root)
                    if self.closing:
                        self.root.destroy()
                        return
        except queue.Empty:
            pass
        self.root.after(100, self.poll)

    def show_preview(self):
        self.animation_token += 1
        token = self.animation_token
        item = self.preview_items[self.results.current()]
        folder = self.manifest.parent
        self.root.update_idletasks()
        bounds = (max(100, min(680, self.image_labels[0].winfo_width()-20)),
                  max(100, min(490, self.image_labels[0].winfo_height()-20)))
        self.photos = []
        for label, key in zip(self.image_labels[:2], ('image', 'atlas')):
            with Image.open(folder / item[key]) as image:
                image = image.copy()
            image.thumbnail(bounds, Image.Resampling.NEAREST)
            photo = ImageTk.PhotoImage(image, master=self.root)
            self.photos.append(photo)
            label.configure(image=photo, text='')
        self.frames = []
        if item['animation']:
            with Image.open(folder / item['animation']) as animation:
                duration = animation.info.get('duration', 400)
                for frame in ImageSequence.Iterator(animation):
                    frame = frame.convert('RGBA')
                    frame.thumbnail(bounds, Image.Resampling.NEAREST)
                    self.frames.append(ImageTk.PhotoImage(frame, master=self.root))
            def tick(i=0):
                if token != self.animation_token or not self.frames:
                    return
                self.image_labels[2].configure(image=self.frames[i % len(self.frames)], text='')
                self.root.after(duration, tick, i + 1)
            tick()
        else:
            self.image_labels[2].configure(image='', text='Este atlas é estático.')

    def open_output(self):
        if self.manifest:
            os.startfile(self.manifest.parent)

    def apply(self):
        if self.busy or not self.manifest:
            return
        if messagebox.askyesno('Aplicar texturas no projeto',
                               'Aplicar este lote em src/main/resources? Um backup será criado antes.\n\n'
                               'Para usar sem recompilar o mod, você também pode instalar apenas o ZIP como pacote de recursos.',
                               parent=self.root):
            try:
                backup = engine.apply(self.manifest)
                self.status.set('Aplicado · backup: ' + str(backup))
                messagebox.showinfo('Texturas aplicadas', f'Backup:\n{backup}\n\nRecompile o mod para distribuir as texturas incorporadas.', parent=self.root)
            except Exception as exc:
                messagebox.showerror('Aplicação interrompida', str(exc), parent=self.root)

    def restore(self):
        if self.busy:
            return
        path = filedialog.askopenfilename(title='Escolha backup.json', initialdir=engine.WORK / 'backups', filetypes=[('Backup JSON', '*.json')], parent=self.root)
        if path:
            try:
                count = engine.restore(path)
                self.status.set(f'Backup restaurado · {count} arquivos')
            except Exception as exc:
                messagebox.showerror('Restauração interrompida', str(exc), parent=self.root)

    def close(self):
        if self.busy:
            self.cancel.set()
            self.closing = True
            self.status.set('Concluindo o estado atual para fechar…')
        else:
            self.root.destroy()


if __name__ == '__main__':
    root = tk.Tk()
    app = Studio(root)
    if '--smoke-test' in sys.argv:
        root.withdraw()
        root.update()
        assert len(app.image_labels) == 3 and app.weapon.current() >= 0
        root.destroy()
        print('GUI OK')
    else:
        root.mainloop()
